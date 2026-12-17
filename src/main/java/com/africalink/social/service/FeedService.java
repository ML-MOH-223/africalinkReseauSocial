package com.africalink.social.service;

import com.africalink.social.dao.PublicationDAO;
import com.africalink.social.dto.EvenementView;
import com.africalink.social.dto.PublicationView;
import com.africalink.social.dto.SuggestionView;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Service métier du Fil d'actualité : publication, réactions, commentaires, signalements,
 * édition et suppression. Réutilise {@link PublicationVisibilityPolicy} pour tous les accès.
 * Aucune dépendance aux classes HttpServlet* ni HttpSession.
 */
public class FeedService {

    public static final String ERROR_EMPTY_PUBLICATION =
            "Écrivez un message ou joignez un fichier avant de publier.";
    public static final String ERROR_PUBLICATION_UNAVAILABLE =
            "Publication introuvable ou inaccessible.";
    public static final String ERROR_EMPTY_COMMENT =
            "Le commentaire ne peut pas être vide.";

    public record MediaUpload(String submittedFileName, String contentType, long sizeBytes, InputStream data) {
    }

    public record FeedData(
            List<PublicationView> publications,
            List<SuggestionView> suggestions,
            List<EvenementView> upcomingEvents,
            String searchQuery) {
    }

    private final PublicationRepository publicationRepository;
    private final ProfilService profilService;
    private final EvenementService evenementService;
    private final MediaStorageService mediaStorageService;

    public FeedService() {
        this(new PublicationDAO(), new ProfilService(), new EvenementService(), new MediaStorageService());
    }

    public FeedService(PublicationRepository publicationRepository, MediaStorageService mediaStorageService) {
        this(publicationRepository, null, null, mediaStorageService);
    }

    public FeedService(PublicationRepository publicationRepository,
                       ProfilService profilService,
                       EvenementService evenementService,
                       MediaStorageService mediaStorageService) {
        this.publicationRepository = publicationRepository;
        this.profilService = profilService;
        this.evenementService = evenementService;
        this.mediaStorageService = mediaStorageService;
    }

    public FeedData loadFeed(Integer currentUserId, String rawSearchQuery) {
        String cleanQuery = rawSearchQuery == null ? "" : rawSearchQuery.trim();
        List<PublicationView> rawPublications =
                publicationRepository.findFeedPublications(currentUserId, cleanQuery);

        List<PublicationView> visiblePublications = new ArrayList<>();
        for (PublicationView pub : rawPublications) {
            if (PublicationVisibilityPolicy.canView(
                    pub.getAuteurId(),
                    pub.getVisibilite(),
                    currentUserId,
                    () -> publicationRepository.isFollower(currentUserId, pub.getAuteurId()))) {
                visiblePublications.add(pub);
            }
        }

        List<SuggestionView> suggestions = profilService != null
                ? profilService.listSuggestions(currentUserId, 4)
                : List.of();
        List<EvenementView> upcomingEvents = evenementService != null
                ? evenementService.listUpcomingEvents(currentUserId, 3)
                : List.of();

        return new FeedData(visiblePublications, suggestions, upcomingEvents, cleanQuery);
    }

    public void publish(Integer authorId, String rawContenu, String rawVisibilite, MediaUpload mediaUpload)
            throws BusinessException, IOException {
        boolean hasText = rawContenu != null && !rawContenu.trim().isEmpty();
        boolean hasFile = mediaUpload != null && mediaUpload.sizeBytes() > 0 && mediaUpload.data() != null;

        if (!hasText && !hasFile) {
            throw new BusinessException(ERROR_EMPTY_PUBLICATION);
        }

        MediaStorageService.SavedMedia savedMedia = null;
        if (hasFile) {
            try {
                savedMedia = mediaStorageService.savePublicationMedia(
                        authorId,
                        mediaUpload.submittedFileName(),
                        mediaUpload.contentType(),
                        mediaUpload.sizeBytes(),
                        mediaUpload.data());
            } catch (AuthException ex) {
                throw new BusinessException(ex.getMessage());
            }
        }

        String finalContent = hasText
                ? rawContenu.trim()
                : "A partagé un fichier : " + savedMedia.originalName();
        String visibilite = PublicationVisibilityPolicy.normalize(rawVisibilite);

        publicationRepository.createPublicationWithMedia(
                authorId,
                finalContent,
                visibilite,
                savedMedia != null ? savedMedia.originalName() : null,
                savedMedia != null ? savedMedia.storedUrl() : null,
                savedMedia != null ? savedMedia.contentType() : null,
                savedMedia != null ? savedMedia.sizeBytes() : null);
    }

    public void toggleReaction(Integer userId, String rawPublicationId) throws BusinessException {
        Integer publicationId = requireVisiblePublicationId(rawPublicationId, userId);
        publicationRepository.toggleReaction(publicationId, userId);
    }

    public void addComment(Integer userId, String rawPublicationId, String rawContenu) throws BusinessException {
        Integer publicationId = requireVisiblePublicationId(rawPublicationId, userId);
        if (rawContenu == null || rawContenu.trim().isEmpty()) {
            throw new BusinessException(ERROR_EMPTY_COMMENT);
        }
        publicationRepository.addComment(publicationId, userId, rawContenu.trim());
    }

    public void reportPublication(Integer userId, String rawPublicationId, String motif) throws BusinessException {
        Integer publicationId = requireVisiblePublicationId(rawPublicationId, userId);
        publicationRepository.reportPublication(publicationId, userId, motif);
    }

    public boolean updatePublication(Integer authorId, String rawPublicationId,
                                     String rawContenu, String rawVisibilite) {
        Integer publicationId = parsePositiveInt(rawPublicationId);
        if (publicationId == null || rawContenu == null || rawContenu.trim().isEmpty()) {
            return false;
        }
        return publicationRepository.updatePublication(
                publicationId, authorId, rawContenu.trim(), PublicationVisibilityPolicy.normalize(rawVisibilite));
    }

    public boolean deletePublication(Integer authorId, String rawPublicationId) {
        Integer publicationId = parsePositiveInt(rawPublicationId);
        if (publicationId == null) {
            return false;
        }
        return publicationRepository.deletePublication(publicationId, authorId);
    }

    private Integer requireVisiblePublicationId(String rawPublicationId, Integer requesterUserId)
            throws BusinessException {
        Integer publicationId = parsePositiveInt(rawPublicationId);
        if (publicationId == null || requesterUserId == null) {
            throw new BusinessException(ERROR_PUBLICATION_UNAVAILABLE);
        }

        PublicationRepository.PublicationAccessInfo access = publicationRepository
                .findPublicationAccess(publicationId)
                .orElseThrow(() -> new BusinessException(ERROR_PUBLICATION_UNAVAILABLE));

        boolean canView = PublicationVisibilityPolicy.canView(
                access.authorId(),
                access.visibility(),
                requesterUserId,
                () -> publicationRepository.isFollower(requesterUserId, access.authorId()));
        if (!canView) {
            throw new BusinessException(ERROR_PUBLICATION_UNAVAILABLE);
        }
        return publicationId;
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
