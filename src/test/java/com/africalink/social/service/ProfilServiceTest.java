package com.africalink.social.service;

import com.africalink.social.dto.SuggestionView;
import com.africalink.social.model.ProfilSocial;
import com.africalink.social.model.Utilisateur;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProfilServiceTest {

    @TempDir
    Path tempDir;

    private StubSocialRepository repository;
    private ProfilService service;

    @BeforeEach
    void setUp() {
        repository = new StubSocialRepository();
        MediaStorageService mediaStorage = new MediaStorageService(
                tempDir.resolve("avatars"),
                tempDir.resolve("media"),
                new MediaAccessRepository() {
                    @Override
                    public Optional<MediaPublicationAccess> findMediaPublicationAccess(String storedUrl) {
                        return Optional.empty();
                    }

                    @Override
                    public boolean isFollower(Integer followerId, Integer targetUserId) {
                        return false;
                    }
                });
        service = new ProfilService(repository, mediaStorage);
    }

    @Test
    void updateProfilRefusesEntireUpdateWhenPseudoIsTakenByAnotherMember() {
        repository.pseudosByUser.put(1, "aminata_d");
        repository.pseudosByUser.put(2, "koffi_m");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.updateProfil(1, "Aminata", "Diallo", "@KOFFI_M", "Sénégal", "Nouvelle bio"));

        assertEquals(ProfilService.ERROR_PSEUDO_TAKEN, ex.getMessage());
        assertEquals(0, repository.updateProfilCalls);
    }

    @Test
    void updateProfilAllowsKeepingOwnCurrentPseudo() throws BusinessException {
        repository.pseudosByUser.put(1, "aminata_d");

        ProfilService.UpdatedProfile result = service.updateProfil(
                1, "Aminata", "Diallo", "@aminata_d", "Côte d'Ivoire", "Bio mise à jour");

        assertEquals(1, repository.updateProfilCalls);
        assertEquals("aminata_d", repository.lastUpdatedPseudo);
        assertEquals("@aminata_d", result.handle());
    }

    @Test
    void updateProfilAcceptsNewAvailablePseudo() throws BusinessException {
        repository.pseudosByUser.put(1, "aminata_d");

        ProfilService.UpdatedProfile result = service.updateProfil(
                1, "Aminata", "Diallo", "  @aminata_lyon  ", "France", "Étudiante");

        assertEquals(1, repository.updateProfilCalls);
        assertEquals("aminata_lyon", repository.lastUpdatedPseudo);
        assertEquals("@aminata_lyon", result.handle());
    }

    @Test
    void toggleFollowRefusesSelfFollow() {
        repository.activeUsers.add(1);

        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.toggleFollow(1, 1));

        assertEquals(ProfilService.ERROR_SELF_FOLLOW, ex.getMessage());
        assertEquals(0, repository.addFollowCalls);
    }

    @Test
    void toggleFollowRefusesNonExistentOrInactiveUser() {
        // Utilisateur 99 inexistant ou inactif (absent de activeUsers)
        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.toggleFollow(1, 99));

        assertEquals(ProfilService.ERROR_TARGET_USER_UNAVAILABLE, ex.getMessage());
        assertEquals(0, repository.addFollowCalls);
    }

    @Test
    void toggleFollowAllowsFollowingActiveUser() throws BusinessException {
        repository.activeUsers.add(2);

        boolean nowFollowing = service.toggleFollow(1, "2");

        assertTrue(nowFollowing);
        assertEquals(1, repository.addFollowCalls);
        assertEquals(0, repository.removeFollowCalls);
    }

    @Test
    void toggleFollowAlwaysAllowsUnfollowingExistingLinkEvenIfTargetIsInactive() throws BusinessException {
        // Lien existant 1 -> 55, même si 55 n'est plus actif
        repository.followLinks.add("1:55");

        boolean nowFollowing = service.toggleFollow(1, 55);

        assertFalse(nowFollowing);
        assertEquals(1, repository.removeFollowCalls);
        assertEquals(0, repository.addFollowCalls);
    }

    @Test
    void toggleFollowRejectsEmptyNonNumericOrNegativeTargetIdsWithoutCrashing() {
        for (String invalid : new String[]{null, "", "   ", "abc", "0", "-4"}) {
            BusinessException ex = assertThrows(BusinessException.class, () ->
                    service.toggleFollow(1, invalid), "Devrait rejeter : " + invalid);
            assertEquals(ProfilService.ERROR_INVALID_USER_ID, ex.getMessage());
        }
        assertEquals(0, repository.addFollowCalls);
        assertEquals(0, repository.removeFollowCalls);
    }

    @Test
    void updatePhotoProfilValidatesFormatAndPersistsUrl() throws Exception {
        BusinessException badFormat = assertThrows(BusinessException.class, () ->
                service.updatePhotoProfil(1, "application/pdf", new ByteArrayInputStream(new byte[]{1, 2, 3})));
        assertTrue(badFormat.getMessage().contains("Format non pris en charge"));
        assertEquals(0, repository.updatePhotoCalls);

        String url = service.updatePhotoProfil(1, "image/png", new ByteArrayInputStream(new byte[]{1, 2, 3}));
        assertTrue(url.startsWith("/media/avatars/avatar_1_"));
        assertEquals(1, repository.updatePhotoCalls);
        assertEquals(url, repository.lastPhotoUrl);
    }

    private static class StubSocialRepository implements SocialRepository {
        final Map<Integer, String> pseudosByUser = new HashMap<>();
        final Set<Integer> activeUsers = new HashSet<>();
        final Set<String> followLinks = new HashSet<>();

        int updateProfilCalls;
        String lastUpdatedPseudo;
        int updatePhotoCalls;
        String lastPhotoUrl;
        int addFollowCalls;
        int removeFollowCalls;

        @Override
        public ProfilSocial findOrCreateProfil(Utilisateur utilisateur) {
            ProfilSocial p = new ProfilSocial();
            p.setUtilisateur(utilisateur);
            p.setPseudo(pseudosByUser.getOrDefault(utilisateur.getIdUtilisateur(), "membre"));
            p.setBiographie("Bio");
            return p;
        }

        @Override
        public boolean isPseudoTakenByOther(String pseudo, Integer currentUserId) {
            return pseudosByUser.entrySet().stream()
                    .anyMatch(e -> !e.getKey().equals(currentUserId)
                            && e.getValue().equalsIgnoreCase(pseudo));
        }

        @Override
        public Utilisateur updateProfil(Integer userId, String prenom, String nom,
                                        String pseudo, String pays, String biographie) {
            this.updateProfilCalls++;
            this.lastUpdatedPseudo = pseudo;
            if (pseudo != null && !pseudo.isBlank()) {
                pseudosByUser.put(userId, pseudo);
            }
            Utilisateur u = new Utilisateur();
            u.setIdUtilisateur(userId);
            u.setPrenom(prenom);
            u.setNom(nom);
            u.setPays(pays);
            return u;
        }

        @Override
        public ProfilSocial updatePhotoProfil(Integer userId, String photoUrl) {
            this.updatePhotoCalls++;
            this.lastPhotoUrl = photoUrl;
            ProfilSocial p = new ProfilSocial();
            p.setPhotoProfil(photoUrl);
            return p;
        }

        @Override
        public long countFollowers(Integer userId) {
            return 0;
        }

        @Override
        public long countFollowing(Integer userId) {
            return 0;
        }

        @Override
        public boolean isFollowing(Integer followerId, Integer targetId) {
            return followLinks.contains(followerId + ":" + targetId);
        }

        @Override
        public boolean isActiveUser(Integer userId) {
            return activeUsers.contains(userId);
        }

        @Override
        public void addFollow(Integer followerId, Integer targetId) {
            this.addFollowCalls++;
            followLinks.add(followerId + ":" + targetId);
        }

        @Override
        public void removeFollow(Integer followerId, Integer targetId) {
            this.removeFollowCalls++;
            followLinks.remove(followerId + ":" + targetId);
        }

        @Override
        public List<SuggestionView> findSuggestions(Integer currentUserId, int limit) {
            return List.of();
        }
    }
}
