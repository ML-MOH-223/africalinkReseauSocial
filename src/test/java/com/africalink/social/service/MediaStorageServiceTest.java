package com.africalink.social.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class MediaStorageServiceTest {

    private static final Integer AUTHOR_ID = 1;
    private static final Integer FOLLOWER_ID = 2;
    private static final Integer STRANGER_ID = 3;

    @TempDir
    Path tempDir;

    private Path avatarDir;
    private Path mediaDir;
    private FakeMediaAccessRepository repo;
    private MediaStorageService service;

    @BeforeEach
    void setUp() throws IOException {
        avatarDir = tempDir.resolve("avatars");
        mediaDir = tempDir.resolve("media");
        Files.createDirectories(avatarDir);
        Files.createDirectories(mediaDir);

        // Fichier sensible hors des dossiers autorisés pour tester les attaques ../
        Files.writeString(tempDir.resolve("secret.txt"), "TOP_SECRET", StandardCharsets.UTF_8);

        repo = new FakeMediaAccessRepository();
        repo.addFollower(FOLLOWER_ID, AUTHOR_ID);
        service = new MediaStorageService(avatarDir, mediaDir, repo);
    }

    @Test
    void publicPublicationMedia_isAccessibleToAuthorAndAnyAuthenticatedUser() throws IOException {
        Files.writeString(mediaDir.resolve("media_1_public.jpg"), "img", StandardCharsets.UTF_8);
        repo.register("/media/files/media_1_public.jpg", AUTHOR_ID, "public", "photo.jpg");

        Optional<MediaStorageService.StoredFile> forAuthor =
                service.resolveAuthorizedPublicationMedia("media_1_public.jpg", AUTHOR_ID);
        Optional<MediaStorageService.StoredFile> forStranger =
                service.resolveAuthorizedPublicationMedia("media_1_public.jpg", STRANGER_ID);

        assertTrue(forAuthor.isPresent());
        assertFalse(forAuthor.get().downloadAttachment());
        assertTrue(forStranger.isPresent());
    }

    @Test
    void privatePublicationMedia_isOnlyAccessibleToAuthor() throws IOException {
        Files.writeString(mediaDir.resolve("media_1_private.pdf"), "pdf", StandardCharsets.UTF_8);
        repo.register("/media/files/media_1_private.pdf", AUTHOR_ID, "prive", "rapport.pdf");

        Optional<MediaStorageService.StoredFile> forAuthor =
                service.resolveAuthorizedPublicationMedia("media_1_private.pdf", AUTHOR_ID);
        Optional<MediaStorageService.StoredFile> forFollower =
                service.resolveAuthorizedPublicationMedia("media_1_private.pdf", FOLLOWER_ID);
        Optional<MediaStorageService.StoredFile> forStranger =
                service.resolveAuthorizedPublicationMedia("media_1_private.pdf", STRANGER_ID);

        assertTrue(forAuthor.isPresent());
        assertTrue(forAuthor.get().downloadAttachment());
        assertEquals("rapport.pdf", forAuthor.get().downloadName());
        assertTrue(forFollower.isEmpty(), "Un abonné ne doit pas accéder au média d'une publication privée");
        assertTrue(forStranger.isEmpty(), "Un inconnu ne doit pas accéder au média d'une publication privée");
    }

    @Test
    void followersPublicationMedia_isAccessibleToAuthorAndFollowerOnly() throws IOException {
        Files.writeString(mediaDir.resolve("media_1_abo.png"), "png", StandardCharsets.UTF_8);
        repo.register("/media/files/media_1_abo.png", AUTHOR_ID, "abonnes", "capture.png");

        assertTrue(service.resolveAuthorizedPublicationMedia("media_1_abo.png", AUTHOR_ID).isPresent());
        assertTrue(service.resolveAuthorizedPublicationMedia("media_1_abo.png", FOLLOWER_ID).isPresent());
        assertTrue(service.resolveAuthorizedPublicationMedia("media_1_abo.png", STRANGER_ID).isEmpty(),
                "Un utilisateur non abonné doit recevoir 404 (Optional.empty)");
    }

    @Test
    void unlinkedMediaFile_returnsEmptyForEveryone() throws IOException {
        Files.writeString(mediaDir.resolve("media_orphan.jpg"), "orphan", StandardCharsets.UTF_8);

        assertTrue(service.resolveAuthorizedPublicationMedia("media_orphan.jpg", AUTHOR_ID).isEmpty());
        assertTrue(service.resolveAuthorizedPublicationMedia("media_orphan.jpg", STRANGER_ID).isEmpty());
    }

    @Test
    void unauthenticatedRequester_isAlwaysDenied() throws IOException {
        Files.writeString(mediaDir.resolve("media_1_pub.jpg"), "img", StandardCharsets.UTF_8);
        repo.register("/media/files/media_1_pub.jpg", AUTHOR_ID, "public", "pub.jpg");
        Files.writeString(avatarDir.resolve("avatar_1.jpg"), "av", StandardCharsets.UTF_8);

        assertTrue(service.resolveAuthorizedPublicationMedia("media_1_pub.jpg", null).isEmpty());
        assertTrue(service.resolveAvatar("avatar_1.jpg", null).isEmpty());
    }

    @Test
    void pathTraversalAndUnsafeFilenames_areRejected() throws IOException {
        String[] payloads = {
                "../secret.txt",
                "..\\secret.txt",
                "sub/media_1.jpg",
                "a..b.jpg",
                "shell.jsp",
                "virus.exe",
                ""
        };

        for (String payload : payloads) {
            assertTrue(service.resolveAuthorizedPublicationMedia(payload, AUTHOR_ID).isEmpty(),
                    "Media payload rejeté : " + payload);
            assertTrue(service.resolveAvatar(payload, AUTHOR_ID).isEmpty(),
                    "Avatar payload rejeté : " + payload);
        }
    }

    @Test
    void saveAvatarAndMedia_validatesFormatsAndStoresSafely() throws Exception {
        String avatarUrl = service.saveAvatar(
                AUTHOR_ID, "image/png", new ByteArrayInputStream("png-bytes".getBytes(StandardCharsets.UTF_8)));
        assertTrue(avatarUrl.startsWith("/media/avatars/avatar_1_"));
        String avatarFilename = avatarUrl.substring("/media/avatars/".length());
        assertTrue(service.resolveAvatar(avatarFilename, FOLLOWER_ID).isPresent());

        assertThrows(AuthException.class, () -> service.saveAvatar(
                AUTHOR_ID, "application/pdf", new ByteArrayInputStream("bad".getBytes(StandardCharsets.UTF_8))));

        MediaStorageService.SavedMedia saved = service.savePublicationMedia(
                AUTHOR_ID, "mon-doc.pdf", "application/pdf", 5,
                new ByteArrayInputStream("hello".getBytes(StandardCharsets.UTF_8)));
        assertTrue(saved.storedUrl().startsWith("/media/files/media_1_"));
        assertTrue(saved.storedUrl().endsWith(".pdf"));

        assertThrows(AuthException.class, () -> service.savePublicationMedia(
                AUTHOR_ID, "script.sh", "text/plain", 5,
                new ByteArrayInputStream("hello".getBytes(StandardCharsets.UTF_8))));
    }

    @Test
    void saveAvatarAndMedia_rejectOversizedFilesWithClearMessage() {
        AuthException avatarEx = assertThrows(AuthException.class, () -> service.saveAvatar(
                AUTHOR_ID, "image/png", MediaStorageService.MAX_AVATAR_BYTES + 1,
                new ByteArrayInputStream(new byte[]{1})));
        assertEquals(MediaStorageService.ERROR_AVATAR_TOO_LARGE, avatarEx.getMessage());

        AuthException mediaEx = assertThrows(AuthException.class, () -> service.savePublicationMedia(
                AUTHOR_ID, "video.mp4", "video/mp4", MediaStorageService.MAX_MEDIA_BYTES + 1,
                new ByteArrayInputStream(new byte[]{1})));
        assertEquals(MediaStorageService.ERROR_MEDIA_TOO_LARGE, mediaEx.getMessage());
    }

    private static final class FakeMediaAccessRepository implements MediaAccessRepository {
        private final Map<String, MediaPublicationAccess> entries = new HashMap<>();
        private final Set<String> follows = new HashSet<>();

        void register(String storedUrl, Integer authorId, String visibility, String originalFileName) {
            entries.put(storedUrl, new MediaPublicationAccess(authorId, visibility, originalFileName));
        }

        void addFollower(Integer followerId, Integer authorId) {
            follows.add(followerId + "->" + authorId);
        }

        @Override
        public Optional<MediaPublicationAccess> findMediaPublicationAccess(String storedUrl) {
            return Optional.ofNullable(entries.get(storedUrl));
        }

        @Override
        public boolean isFollower(Integer followerId, Integer authorId) {
            return follows.contains(followerId + "->" + authorId);
        }
    }
}
