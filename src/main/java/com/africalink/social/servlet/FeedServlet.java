package com.africalink.social.servlet;

import com.africalink.social.dao.EvenementDAO;
import com.africalink.social.dao.PublicationDAO;
import com.africalink.social.dao.SocialDAO;
import com.africalink.social.model.Utilisateur;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;

/**
 * Servlet du Fil d'actualité (/fil) connecté aux tables publications, fichiers,
 * medias_publications, reactions, commentaires, abonnements, signalements et evenements.
 */
@WebServlet(name = "FeedServlet", urlPatterns = {"/fil", "/feed"})
@MultipartConfig(
        maxFileSize = 25 * 1024 * 1024,
        maxRequestSize = 30 * 1024 * 1024
)
public class FeedServlet extends HttpServlet {

    private static final String FEED_VIEW = "/WEB-INF/views/fil.jsp";

    private static final Map<String, String> ALLOWED_EXTENSIONS = Map.ofEntries(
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

    private PublicationDAO publicationDAO;
    private SocialDAO socialDAO;
    private EvenementDAO evenementDAO;

    @Override
    public void init() {
        this.publicationDAO = new PublicationDAO();
        this.socialDAO = new SocialDAO();
        this.evenementDAO = new EvenementDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Utilisateur currentUser = getCurrentUser(request);
        String query = request.getParameter("q");

        request.setAttribute("publications", publicationDAO.findFeedPublications(currentUser.getIdUtilisateur(), query));
        request.setAttribute("suggestions", socialDAO.findSuggestions(currentUser.getIdUtilisateur(), 4));
        request.setAttribute("upcomingEvents", evenementDAO.findUpcomingEvents(currentUser.getIdUtilisateur(), 3));
        request.setAttribute("searchQuery", query == null ? "" : query.trim());
        request.setAttribute("activePage", "fil");
        request.setAttribute("pageTitle", "Fil d'actualité — AfricaLink-Social");

        request.getRequestDispatcher(FEED_VIEW).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        Utilisateur currentUser = getCurrentUser(request);
        HttpSession session = request.getSession(false);

        String action = request.getParameter("action");
        if (action == null || action.isBlank()) {
            action = "publish";
        }

        switch (action) {
            case "react" -> {
                Integer pubId = parseInt(request.getParameter("publicationId"));
                if (pubId != null) {
                    publicationDAO.toggleReaction(pubId, currentUser.getIdUtilisateur());
                }
            }
            case "comment" -> {
                Integer pubId = parseInt(request.getParameter("publicationId"));
                String contenu = request.getParameter("contenu");
                if (pubId != null && contenu != null && !contenu.trim().isEmpty()) {
                    publicationDAO.addComment(pubId, currentUser.getIdUtilisateur(), contenu);
                }
            }
            case "report" -> {
                Integer pubId = parseInt(request.getParameter("publicationId"));
                if (pubId != null) {
                    publicationDAO.reportPublication(pubId, currentUser.getIdUtilisateur(), "Contenu inapproprié");
                    if (session != null) {
                        session.setAttribute("feedFlash", "Signalement enregistré en base de données.");
                    }
                }
            }
            case "follow" -> {
                Integer targetId = parseInt(request.getParameter("targetUserId"));
                if (targetId != null) {
                    socialDAO.toggleFollow(currentUser.getIdUtilisateur(), targetId);
                }
            }
            case "update" -> {
                Integer pubId = parseInt(request.getParameter("publicationId"));
                String contenu = request.getParameter("contenu");
                String visibilite = request.getParameter("visibilite");
                String flashAttr = "/profil".equals(request.getParameter("returnTo")) ? "profileFlash" : "feedFlash";
                if (pubId != null && contenu != null && !contenu.trim().isEmpty()) {
                    boolean updated = publicationDAO.updatePublication(
                            pubId, currentUser.getIdUtilisateur(), contenu, visibilite);
                    if (updated && session != null) {
                        session.setAttribute(flashAttr, "Publication modifiée avec succès.");
                    }
                }
            }
            case "delete" -> {
                Integer pubId = parseInt(request.getParameter("publicationId"));
                String flashAttr = "/profil".equals(request.getParameter("returnTo")) ? "profileFlash" : "feedFlash";
                if (pubId != null) {
                    boolean deleted = publicationDAO.deletePublication(pubId, currentUser.getIdUtilisateur());
                    if (deleted && session != null) {
                        session.setAttribute(flashAttr, "Publication supprimée.");
                    }
                }
            }
            default -> handlePublish(request, session, currentUser);
        }

        String returnTo = request.getParameter("returnTo");
        if ("/profil".equals(returnTo)) {
            response.sendRedirect(request.getContextPath() + "/profil");
        } else {
            response.sendRedirect(request.getContextPath() + "/fil");
        }
    }

    private void handlePublish(HttpServletRequest request, HttpSession session, Utilisateur currentUser)
            throws ServletException, IOException {
        String contenu = request.getParameter("contenu");
        String visibilite = request.getParameter("visibilite");
        Part mediaPart = null;

        if (request.getContentType() != null && request.getContentType().toLowerCase().startsWith("multipart/")) {
            mediaPart = request.getPart("mediaFile");
        }

        boolean hasText = contenu != null && !contenu.trim().isEmpty();
        boolean hasFile = mediaPart != null && mediaPart.getSize() > 0;

        if (!hasText && !hasFile) {
            if (session != null) {
                session.setAttribute("feedError", "Écrivez un message ou joignez un fichier avant de publier.");
            }
            return;
        }

        String originalName = null;
        String storedUrl = null;
        String mimeType = null;
        Long fileSize = null;

        if (hasFile) {
            String submitted = mediaPart.getSubmittedFileName();
            originalName = submitted == null ? "fichier" : Paths.get(submitted).getFileName().toString();
            String ext = extractExtension(originalName);
            if (ext == null || !ALLOWED_EXTENSIONS.containsKey(ext)) {
                if (session != null) {
                    session.setAttribute("feedError",
                            "Format non autorisé. Utilisez une image, une vidéo (MP4/WEBM/MOV) ou un document (PDF/DOC/TXT).");
                }
                return;
            }

            mimeType = mediaPart.getContentType();
            if (mimeType == null || mimeType.isBlank() || "application/octet-stream".equals(mimeType)) {
                mimeType = ALLOWED_EXTENSIONS.get(ext);
            }
            fileSize = mediaPart.getSize();

            Files.createDirectories(MediaFileServlet.MEDIA_DIR);
            String storedFilename = "media_" + currentUser.getIdUtilisateur() + "_" + System.currentTimeMillis() + ext;
            Path dest = MediaFileServlet.MEDIA_DIR.resolve(storedFilename);
            try (InputStream in = mediaPart.getInputStream()) {
                Files.copy(in, dest, StandardCopyOption.REPLACE_EXISTING);
            }
            storedUrl = "/media/files/" + storedFilename;
        }

        String finalContent = hasText ? contenu.trim() : "A partagé un fichier : " + originalName;
        publicationDAO.createPublicationWithMedia(
                currentUser.getIdUtilisateur(),
                finalContent,
                visibilite,
                originalName,
                storedUrl,
                mimeType,
                fileSize);

        if (session != null) {
            session.setAttribute("feedFlash", "Votre publication a été enregistrée.");
        }
    }

    private static String extractExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) {
            return null;
        }
        return filename.substring(dot).toLowerCase();
    }

    private static Utilisateur getCurrentUser(HttpServletRequest request) {
        return (Utilisateur) request.getSession(false).getAttribute("utilisateur");
    }

    private static Integer parseInt(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return Integer.valueOf(raw.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
