package com.africalink.social.service;

import com.africalink.social.dto.PublicationView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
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

class FeedServiceTest {

    private static final Integer AUTHOR = 1;
    private static final Integer FOLLOWER = 2;
    private static final Integer OTHER = 3;

    @TempDir
    Path tempDir;

    private StubPublicationRepository repository;
    private FeedService service;

    @BeforeEach
    void setUp() {
        repository = new StubPublicationRepository();
        MediaStorageService mediaStorage = new MediaStorageService(
                tempDir.resolve("avatars"),
                tempDir.resolve("media"),
                repository);
        service = new FeedService(repository, mediaStorage);
    }

    @Test
    void visibilityPolicyEnforcesSingleRuleAcrossPublicAbonnesPrive() {
        assertTrue(PublicationVisibilityPolicy.canView(AUTHOR, "public", OTHER, () -> false));
        assertTrue(PublicationVisibilityPolicy.canView(AUTHOR, "prive", AUTHOR, () -> false));
        assertFalse(PublicationVisibilityPolicy.canView(AUTHOR, "prive", FOLLOWER, () -> true));
        assertTrue(PublicationVisibilityPolicy.canView(AUTHOR, "abonnes", FOLLOWER, () -> true));
        assertFalse(PublicationVisibilityPolicy.canView(AUTHOR, "abonnes", OTHER, () -> false));
        assertFalse(PublicationVisibilityPolicy.canView(AUTHOR, "public", null, () -> false));
    }

    @Test
    void reactCommentReportRefusePrivatePublicationForNonAuthorWithSameErrorAsMissing() {
        repository.register(10, AUTHOR, "prive");

        BusinessException reactPrivate = assertThrows(BusinessException.class, () ->
                service.toggleReaction(OTHER, "10"));
        BusinessException reactMissing = assertThrows(BusinessException.class, () ->
                service.toggleReaction(OTHER, "999"));
        assertEquals(FeedService.ERROR_PUBLICATION_UNAVAILABLE, reactPrivate.getMessage());
        assertEquals(reactPrivate.getMessage(), reactMissing.getMessage());

        BusinessException commentPrivate = assertThrows(BusinessException.class, () ->
                service.addComment(OTHER, "10", "Salut"));
        assertEquals(FeedService.ERROR_PUBLICATION_UNAVAILABLE, commentPrivate.getMessage());

        BusinessException reportPrivate = assertThrows(BusinessException.class, () ->
                service.reportPublication(OTHER, "10", "Spam"));
        assertEquals(FeedService.ERROR_PUBLICATION_UNAVAILABLE, reportPrivate.getMessage());

        assertEquals(0, repository.reactionCalls);
        assertEquals(0, repository.commentCalls);
        assertEquals(0, repository.reportCalls);
    }

    @Test
    void reactCommentReportEnforceFollowerRuleOnAbonnesPublication() throws BusinessException {
        repository.register(20, AUTHOR, "abonnes");
        repository.addFollower(FOLLOWER, AUTHOR);

        // Non-abonné refusé
        assertThrows(BusinessException.class, () -> service.toggleReaction(OTHER, "20"));
        assertThrows(BusinessException.class, () -> service.addComment(OTHER, "20", "Test"));
        assertThrows(BusinessException.class, () -> service.reportPublication(OTHER, "20", "Motif"));
        assertEquals(0, repository.reactionCalls);

        // Abonné autorisé
        service.toggleReaction(FOLLOWER, "20");
        service.addComment(FOLLOWER, "20", "Super !");
        service.reportPublication(FOLLOWER, "20", "Contenu inapproprié");
        assertEquals(1, repository.reactionCalls);
        assertEquals(1, repository.commentCalls);
        assertEquals(1, repository.reportCalls);
    }

    @Test
    void authorCanInteractWithOwnPrivatePublication() throws BusinessException {
        repository.register(30, AUTHOR, "prive");

        service.toggleReaction(AUTHOR, "30");
        service.addComment(AUTHOR, "30", "Note personnelle");

        assertEquals(1, repository.reactionCalls);
        assertEquals(1, repository.commentCalls);
    }

    @Test
    void invalidPublicationIdsAreRejectedWithoutCrashing() {
        for (String badId : new String[]{null, "", "   ", "abc", "0", "-7"}) {
            BusinessException ex = assertThrows(BusinessException.class, () ->
                    service.toggleReaction(AUTHOR, badId));
            assertEquals(FeedService.ERROR_PUBLICATION_UNAVAILABLE, ex.getMessage());
        }
        assertFalse(service.updatePublication(AUTHOR, "abc", "Texte", "public"));
        assertFalse(service.deletePublication(AUTHOR, "abc"));
    }

    @Test
    void loadFeedAppliesVisibilityPolicyToReturnedPublications() {
        repository.addFollower(FOLLOWER, AUTHOR);
        repository.feedViews.add(view(1, AUTHOR, "public"));
        repository.feedViews.add(view(2, AUTHOR, "abonnes"));
        repository.feedViews.add(view(3, AUTHOR, "prive"));

        FeedService.FeedData forOther = service.loadFeed(OTHER, "");
        assertEquals(1, forOther.publications().size());
        assertEquals(1, forOther.publications().get(0).getIdPublication());

        FeedService.FeedData forFollower = service.loadFeed(FOLLOWER, "");
        assertEquals(2, forFollower.publications().size());

        FeedService.FeedData forAuthor = service.loadFeed(AUTHOR, "");
        assertEquals(3, forAuthor.publications().size());
    }

    @Test
    void publishRejectsEmptyContentWithoutFileAndRejectsOversizedFile() {
        BusinessException emptyEx = assertThrows(BusinessException.class, () ->
                service.publish(AUTHOR, "   ", "public", null));
        assertEquals(FeedService.ERROR_EMPTY_PUBLICATION, emptyEx.getMessage());

        FeedService.MediaUpload tooBig = new FeedService.MediaUpload(
                "gros.mp4", "video/mp4", MediaStorageService.MAX_MEDIA_BYTES + 1,
                new ByteArrayInputStream(new byte[]{1}));
        BusinessException sizeEx = assertThrows(BusinessException.class, () ->
                service.publish(AUTHOR, "Vidéo", "public", tooBig));
        assertEquals(MediaStorageService.ERROR_MEDIA_TOO_LARGE, sizeEx.getMessage());
        assertEquals(0, repository.createCalls);
    }

    @Test
    void publishWithValidFileOnlyGeneratesDefaultCaptionAndPersists() throws Exception {
        FeedService.MediaUpload upload = new FeedService.MediaUpload(
                "photo.jpg", "image/jpeg", 4,
                new ByteArrayInputStream("jpeg".getBytes(StandardCharsets.UTF_8)));

        service.publish(AUTHOR, "", "abonnes", upload);

        assertEquals(1, repository.createCalls);
        assertEquals("A partagé un fichier : photo.jpg", repository.lastCreatedContent);
        assertEquals("abonnes", repository.lastCreatedVisibility);
    }

    private static PublicationView view(Integer id, Integer authorId, String visibility) {
        return new PublicationView(
                id, authorId, "Auteur", "AU", null, "@auteur", "Mali",
                "Contenu", visibility, "À l'instant", 0L, false, List.of(), List.of());
    }

    private static final class StubPublicationRepository implements PublicationRepository {
        final Map<Integer, PublicationAccessInfo> publications = new HashMap<>();
        final Set<String> follows = new HashSet<>();
        final List<PublicationView> feedViews = new ArrayList<>();

        int createCalls;
        String lastCreatedContent;
        String lastCreatedVisibility;
        int reactionCalls;
        int commentCalls;
        int reportCalls;

        void register(Integer pubId, Integer authorId, String visibility) {
            publications.put(pubId, new PublicationAccessInfo(pubId, authorId, visibility));
        }

        void addFollower(Integer followerId, Integer authorId) {
            follows.add(followerId + "->" + authorId);
        }

        @Override
        public List<PublicationView> findFeedPublications(Integer currentUserId, String searchQuery) {
            return feedViews;
        }

        @Override
        public List<PublicationView> findByAuthor(Integer authorId, Integer currentUserId) {
            return List.of();
        }

        @Override
        public long countByAuthor(Integer authorId) {
            return 0;
        }

        @Override
        public Optional<PublicationAccessInfo> findPublicationAccess(Integer publicationId) {
            return Optional.ofNullable(publications.get(publicationId));
        }

        @Override
        public void createPublicationWithMedia(Integer authorId, String contenu, String visibilite,
                                               String nomFichier, String urlStockage,
                                               String typeMime, Long tailleOctets) {
            this.createCalls++;
            this.lastCreatedContent = contenu;
            this.lastCreatedVisibility = visibilite;
        }

        @Override
        public void toggleReaction(Integer publicationId, Integer userId) {
            this.reactionCalls++;
        }

        @Override
        public void addComment(Integer publicationId, Integer authorId, String contenu) {
            this.commentCalls++;
        }

        @Override
        public void reportPublication(Integer publicationId, Integer userId, String motif) {
            this.reportCalls++;
        }

        @Override
        public boolean updatePublication(Integer publicationId, Integer authorId,
                                         String newContenu, String newVisibilite) {
            PublicationAccessInfo info = publications.get(publicationId);
            return info != null && info.authorId().equals(authorId);
        }

        @Override
        public boolean deletePublication(Integer publicationId, Integer authorId) {
            PublicationAccessInfo info = publications.get(publicationId);
            return info != null && info.authorId().equals(authorId);
        }

        @Override
        public Optional<MediaPublicationAccess> findMediaPublicationAccess(String storedUrl) {
            return Optional.empty();
        }

        @Override
        public boolean isFollower(Integer followerId, Integer targetUserId) {
            return follows.contains(followerId + "->" + targetUserId);
        }
    }
}
