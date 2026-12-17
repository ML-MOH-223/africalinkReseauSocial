package com.africalink.social.service;

import com.africalink.social.dao.PublicationDAO;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Service métier centralisant le stockage, la validation, la protection contre la traversée
 * de répertoire et le contrôle d'accès aux avatars et pièces jointes des publications.
 */
public class MediaStorageService {

    public static final Path DEFAULT_AVATAR_DIR = Paths.get(
            System.getProperty("user.home"), "africalink-uploads", "avatars");
    public static final Path DEFAULT_MEDIA_DIR = Paths.get(
            System.getProperty("user.home"), "africalink-uploads", "media");

    public static final long MAX_AVATAR_BYTES = 5L * 1024 * 1024;
    public static final long MAX_MEDIA_BYTES = 25L * 1024 * 1024;

    public static final String ERROR_AVATAR_TOO_LARGE =
            "L'image est trop volumineuse (taille maximale autorisée : 5 Mo).";
    public static final String ERROR_MEDIA_TOO_LARGE =
            "Le fichier est trop volumineux (taille maximale autorisée : 25 Mo).";

    private static final Pattern SAFE_AVATAR_NAME =
            Pattern.compile("^[a-zA-Z0-9_-]+\\.(jpg|jpeg|png|webp|gif)$");
    private static final Pattern SAFE_MEDIA_NAME =
            Pattern.compile("^[a-zA-Z0-9_-]+\\.(jpg|jpeg|png|webp|gif|mp4|webm|ogg|mov|pdf|doc|docx|txt)$");

    private static final Map<String, String> ALLOWED_AVATAR_MIME_EXT = Map.of(
            "image/jpeg", ".jpg",
            "image/jpg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp",
            "image/gif", ".gif"
    );

    private static final Map<String, String> ALLOWED_MEDIA_EXTENSIONS = Map.ofEntries(
            Map.entry(".jpg", "image/jpeg"),
            Map.entry(".jpeg", "image/jpeg"),
            Map.entry(".png", "image/png"),
            Map.entry(".webp", "image/webp"),
            Map.entry(".gif", "image/gif"),
            Map.entry(".mp4", "video/mp4"),
            Map.entry(".webm", "video/webm"),
            Map.entry(".ogg", "video/ogg"),
            Map.entry(".mov", "video/quicktime"),
            Map.entry(".pdf", "application/pdf"),
            Map.entry(".doc", "application/msword"),
            Map.entry(".docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document"),
            Map.entry(".txt", "text/plain")
    );

    public record SavedMedia(String originalName, String storedUrl, String contentType, long sizeBytes) {
    }

    public record StoredFile(Path path, String contentType, long sizeBytes, boolean downloadAttachment, String downloadName) {
    }

    private final Path avatarDir;
    private final Path mediaDir;
    private final MediaAccessRepository accessRepository;

    public MediaStorageService() {
        this(DEFAULT_AVATAR_DIR, DEFAULT_MEDIA_DIR, new PublicationDAO());
    }

    public MediaStorageService(Path avatarDir, Path mediaDir, MediaAccessRepository accessRepository) {
        this.avatarDir = avatarDir.toAbsolutePath().normalize();
        this.mediaDir = mediaDir.toAbsolutePath().normalize();
        this.accessRepository = accessRepository;
    }

    /**
     * Valide et enregistre une photo de profil sur disque, puis renvoie l'URL relative `/media/avatars/...`.
     */
    public String saveAvatar(Integer userId, String contentType, InputStream data)
            throws AuthException, IOException {
        return saveAvatar(userId, contentType, -1L, data);
    }

    /**
     * Valide (type et taille max 5 Mo) et enregistre une photo de profil sur disque.
     */
    public String saveAvatar(Integer userId, String contentType, long sizeBytes, InputStream data)
            throws AuthException, IOException {
        if (userId == null || data == null) {
            throw new AuthException("Veuillez sélectionner une image (JPG, PNG, WEBP ou GIF).");
        }
        if (sizeBytes == 0) {
            throw new AuthException("Veuillez sélectionner une image (JPG, PNG, WEBP ou GIF).");
        }
        if (sizeBytes > MAX_AVATAR_BYTES) {
            throw new AuthException(ERROR_AVATAR_TOO_LARGE);
        }
        String ext = contentType == null ? null : ALLOWED_AVATAR_MIME_EXT.get(contentType.toLowerCase());
        if (ext == null) {
            throw new AuthException("Format non pris en charge. Utilisez une image JPG, PNG, WEBP ou GIF.");
        }

        Files.createDirectories(avatarDir);
        String filename = "avatar_" + userId + "_" + System.currentTimeMillis() + ext;
        Path destination = avatarDir.resolve(filename).normalize();
        if (!destination.startsWith(avatarDir)) {
            throw new AuthException("Nom de fichier invalide.");
        }

        copyWithLimit(data, destination, MAX_AVATAR_BYTES, ERROR_AVATAR_TOO_LARGE);
        return "/media/avatars/" + filename;
    }

    /**
     * Valide (type et taille max 25 Mo) et enregistre un fichier joint à une publication sur disque.
     */
    public SavedMedia savePublicationMedia(Integer userId, String submittedFileName,
                                           String rawContentType, long sizeBytes, InputStream data)
            throws AuthException, IOException {
        if (userId == null || data == null || sizeBytes <= 0) {
            throw new AuthException("Fichier invalide ou vide.");
        }
        if (sizeBytes > MAX_MEDIA_BYTES) {
            throw new AuthException(ERROR_MEDIA_TOO_LARGE);
        }

        String originalName = submittedFileName == null || submittedFileName.isBlank()
                ? "fichier"
                : Paths.get(submittedFileName).getFileName().toString();
        String ext = extractExtension(originalName);
        if (ext == null || !ALLOWED_MEDIA_EXTENSIONS.containsKey(ext)) {
            throw new AuthException(
                    "Format non autorisé. Utilisez une image, une vidéo (MP4/WEBM/MOV) ou un document (PDF/DOC/TXT).");
        }

        String mimeType = rawContentType;
        if (mimeType == null || mimeType.isBlank() || "application/octet-stream".equalsIgnoreCase(mimeType)) {
            mimeType = ALLOWED_MEDIA_EXTENSIONS.get(ext);
        }

        Files.createDirectories(mediaDir);
        String storedFilename = "media_" + userId + "_" + System.currentTimeMillis() + ext;
        Path destination = mediaDir.resolve(storedFilename).normalize();
        if (!destination.startsWith(mediaDir)) {
            throw new AuthException("Nom de fichier invalide.");
        }

        long written = copyWithLimit(data, destination, MAX_MEDIA_BYTES, ERROR_MEDIA_TOO_LARGE);
        return new SavedMedia(originalName, "/media/files/" + storedFilename, mimeType, written);
    }

    /**
     * Résout un avatar de manière sécurisée (anti-traversée de répertoire) pour un utilisateur connecté.
     */
    public Optional<StoredFile> resolveAvatar(String filename, Integer requesterUserId) throws IOException {
        if (requesterUserId == null || !isSafeFilename(filename, SAFE_AVATAR_NAME)) {
            return Optional.empty();
        }
        return resolveSafeFile(avatarDir, filename, "image/jpeg", false, filename);
    }

    /**
     * Résout un média de publication uniquement si :
     * 1. L'utilisateur est connecté ;
     * 2. Le nom de fichier est sûr (aucune traversée de répertoire) ;
     * 3. Une publication est effectivement liée à ce fichier en base ;
     * 4. L'utilisateur a le droit de voir cette publication (public, abonnes ou prive).
     * Sinon renvoie Optional.empty() (404 côté servlet).
     */
    public Optional<StoredFile> resolveAuthorizedPublicationMedia(String filename, Integer requesterUserId)
            throws IOException {
        if (requesterUserId == null || !isSafeFilename(filename, SAFE_MEDIA_NAME)) {
            return Optional.empty();
        }

        String storedUrl = "/media/files/" + filename;
        Optional<MediaAccessRepository.MediaPublicationAccess> accessOpt =
                accessRepository.findMediaPublicationAccess(storedUrl);
        if (accessOpt.isEmpty()) {
            return Optional.empty();
        }

        MediaAccessRepository.MediaPublicationAccess access = accessOpt.get();
        if (!canViewPublication(access, requesterUserId)) {
            return Optional.empty();
        }

        String ext = extractExtension(filename);
        String fallbackMime = ext != null ? ALLOWED_MEDIA_EXTENSIONS.getOrDefault(ext, "application/octet-stream")
                : "application/octet-stream";
        boolean isInlineMedia = fallbackMime.startsWith("image/") || fallbackMime.startsWith("video/");
        String downloadName = access.originalFileName() != null && !access.originalFileName().isBlank()
                ? access.originalFileName()
                : filename;

        return resolveSafeFile(mediaDir, filename, fallbackMime, !isInlineMedia, downloadName);
    }

    private boolean canViewPublication(MediaAccessRepository.MediaPublicationAccess access, Integer requesterUserId) {
        return PublicationVisibilityPolicy.canView(
                access.authorId(),
                access.visibility(),
                requesterUserId,
                () -> accessRepository.isFollower(requesterUserId, access.authorId()));
    }

    private static long copyWithLimit(InputStream in, Path destination, long maxBytes, String errorMessage)
            throws AuthException, IOException {
        long total = 0;
        byte[] buffer = new byte[8192];
        try (OutputStream out = Files.newOutputStream(destination)) {
            int read;
            while ((read = in.read(buffer)) != -1) {
                total += read;
                if (total > maxBytes) {
                    out.close();
                    Files.deleteIfExists(destination);
                    throw new AuthException(errorMessage);
                }
                out.write(buffer, 0, read);
            }
        } catch (IOException ex) {
            Files.deleteIfExists(destination);
            throw ex;
        }
        return total;
    }

    private Optional<StoredFile> resolveSafeFile(Path baseDir, String filename, String fallbackMime,
                                                 boolean downloadAttachment, String downloadName) throws IOException {
        Path file = baseDir.resolve(filename).normalize();
        if (!file.startsWith(baseDir) || !Files.isRegularFile(file)) {
            return Optional.empty();
        }

        String contentType = Files.probeContentType(file);
        if (contentType == null || contentType.isBlank()) {
            contentType = fallbackMime;
        }
        return Optional.of(new StoredFile(file, contentType, Files.size(file), downloadAttachment, downloadName));
    }

    private static boolean isSafeFilename(String filename, Pattern allowedPattern) {
        if (filename == null || filename.isBlank()) {
            return false;
        }
        if (filename.contains("..") || filename.contains("/") || filename.contains("\\")) {
            return false;
        }
        return allowedPattern.matcher(filename).matches();
    }

    private static String extractExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) {
            return null;
        }
        return filename.substring(dot).toLowerCase();
    }
}
