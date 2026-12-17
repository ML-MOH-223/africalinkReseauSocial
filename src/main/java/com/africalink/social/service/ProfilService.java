package com.africalink.social.service;

import com.africalink.social.dao.PublicationDAO;
import com.africalink.social.dao.SocialDAO;
import com.africalink.social.dto.EvenementView;
import com.africalink.social.dto.GroupeView;
import com.africalink.social.dto.PublicationView;
import com.africalink.social.dto.SuggestionView;
import com.africalink.social.model.ProfilSocial;
import com.africalink.social.model.Utilisateur;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/**
 * Service métier du profil social et des abonnements.
 * Aucune dépendance aux classes HttpServlet* ni HttpSession.
 */
public class ProfilService {

    public static final String ERROR_PSEUDO_TAKEN = "Ce pseudo est déjà utilisé par un autre membre.";
    public static final String ERROR_SELF_FOLLOW = "Vous ne pouvez pas vous abonner à votre propre compte.";
    public static final String ERROR_TARGET_USER_UNAVAILABLE = "Cet utilisateur est introuvable ou inactif.";
    public static final String ERROR_INVALID_USER_ID = "Identifiant d'utilisateur invalide.";

    public record ProfileData(
            ProfilSocial profil,
            String handle,
            long publicationsCount,
            long followersCount,
            long followingCount,
            List<PublicationView> publications,
            List<GroupeView> groups,
            List<EvenementView> events) {
    }

    public record UpdatedProfile(Utilisateur utilisateur, ProfilSocial profil, String handle) {
    }

    private final SocialRepository socialRepository;
    private final PublicationRepository publicationRepository;
    private final GroupeService groupeService;
    private final EvenementService evenementService;
    private final MediaStorageService mediaStorageService;

    public ProfilService() {
        this(new SocialDAO(), new PublicationDAO(), new GroupeService(),
                new EvenementService(), new MediaStorageService());
    }

    public ProfilService(SocialRepository socialRepository, MediaStorageService mediaStorageService) {
        this(socialRepository, null, null, null, mediaStorageService);
    }

    public ProfilService(SocialRepository socialRepository,
                         PublicationRepository publicationRepository,
                         GroupeService groupeService,
                         EvenementService evenementService,
                         MediaStorageService mediaStorageService) {
        this.socialRepository = socialRepository;
        this.publicationRepository = publicationRepository;
        this.groupeService = groupeService;
        this.evenementService = evenementService;
        this.mediaStorageService = mediaStorageService;
    }

    public ProfilSocial findOrCreateProfil(Utilisateur utilisateur) {
        return socialRepository.findOrCreateProfil(utilisateur);
    }

    public ProfileData loadProfile(Utilisateur currentUser) {
        Integer uid = currentUser.getIdUtilisateur();
        ProfilSocial profil = socialRepository.findOrCreateProfil(currentUser);
        return new ProfileData(
                profil,
                formatHandle(profil.getPseudo()),
                publicationRepository.countByAuthor(uid),
                socialRepository.countFollowers(uid),
                socialRepository.countFollowing(uid),
                publicationRepository.findByAuthor(uid, uid),
                groupeService.listUserGroups(uid),
                evenementService.listUserEvents(uid));
    }

    /**
     * Valide et met à jour le profil de l'utilisateur connecté.
     * Si le pseudo est déjà pris par un autre membre, refuse toute la mise à jour.
     */
    public UpdatedProfile updateProfil(Integer userId, String prenom, String nom,
                                       String rawPseudo, String country, String bio) throws BusinessException {
        if (userId == null) {
            throw new BusinessException(ERROR_INVALID_USER_ID);
        }

        String cleanPseudo = cleanPseudo(rawPseudo);
        if (!cleanPseudo.isEmpty() && socialRepository.isPseudoTakenByOther(cleanPseudo, userId)) {
            throw new BusinessException(ERROR_PSEUDO_TAKEN);
        }

        Utilisateur updated = socialRepository.updateProfil(userId, prenom, nom, cleanPseudo, country, bio);
        ProfilSocial profil = socialRepository.findOrCreateProfil(updated);
        return new UpdatedProfile(updated, profil, formatHandle(profil.getPseudo()));
    }

    /**
     * Valide et enregistre la photo de profil sur disque puis met à jour `profils_sociaux.photo_profil`.
     */
    public String updatePhotoProfil(Integer userId, String contentType, InputStream data)
            throws BusinessException, IOException {
        return updatePhotoProfil(userId, contentType, -1L, data);
    }

    public String updatePhotoProfil(Integer userId, String contentType, long sizeBytes, InputStream data)
            throws BusinessException, IOException {
        if (userId == null) {
            throw new BusinessException(ERROR_INVALID_USER_ID);
        }
        try {
            String photoUrl = mediaStorageService.saveAvatar(userId, contentType, sizeBytes, data);
            socialRepository.updatePhotoProfil(userId, photoUrl);
            return photoUrl;
        } catch (AuthException ex) {
            throw new BusinessException(ex.getMessage());
        }
    }

    /**
     * Bascule l'abonnement à partir d'un identifiant textuel sans provoquer d'erreur 500 sur ID invalide.
     *
     * @return true si nouvellement abonné, false si désabonné
     */
    public boolean toggleFollow(Integer followerId, String rawTargetId) throws BusinessException {
        Integer targetId = parsePositiveInt(rawTargetId);
        if (targetId == null) {
            throw new BusinessException(ERROR_INVALID_USER_ID);
        }
        return toggleFollow(followerId, targetId);
    }

    /**
     * Bascule l'abonnement côté serveur :
     * - refuse soi-même ;
     * - autorise toujours le désabonnement d'un lien existant ;
     * - refuse l'abonnement à un utilisateur inexistant ou non actif.
     *
     * @return true si nouvellement abonné, false si désabonné
     */
    public boolean toggleFollow(Integer followerId, Integer targetId) throws BusinessException {
        if (followerId == null || targetId == null || targetId <= 0) {
            throw new BusinessException(ERROR_INVALID_USER_ID);
        }
        if (followerId.equals(targetId)) {
            throw new BusinessException(ERROR_SELF_FOLLOW);
        }

        if (socialRepository.isFollowing(followerId, targetId)) {
            socialRepository.removeFollow(followerId, targetId);
            return false;
        }

        if (!socialRepository.isActiveUser(targetId)) {
            throw new BusinessException(ERROR_TARGET_USER_UNAVAILABLE);
        }

        socialRepository.addFollow(followerId, targetId);
        return true;
    }

    public List<SuggestionView> listSuggestions(Integer currentUserId, int limit) {
        return socialRepository.findSuggestions(currentUserId, limit);
    }

    public static String formatHandle(String pseudo) {
        if (pseudo == null || pseudo.isBlank()) {
            return "@membre";
        }
        String trimmed = pseudo.trim();
        return trimmed.startsWith("@") ? trimmed : "@" + trimmed;
    }

    private static String cleanPseudo(String rawPseudo) {
        if (rawPseudo == null) {
            return "";
        }
        return rawPseudo.trim().replaceFirst("^@", "").trim();
    }

    private static Integer parsePositiveInt(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            int val = Integer.parseInt(raw.trim());
            return val > 0 ? val : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
