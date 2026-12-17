package com.africalink.social.servlet;

import com.africalink.social.dao.EvenementDAO;
import com.africalink.social.dao.PublicationDAO;
import com.africalink.social.dao.SocialDAO;
import com.africalink.social.model.Utilisateur;
import com.africalink.social.service.AuthException;
import com.africalink.social.service.MediaStorageService;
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

    private PublicationDAO publicationDAO;
    private SocialDAO socialDAO;
    private EvenementDAO evenementDAO;
    private MediaStorageService mediaStorageService;

    @Override
    public void init() {
        this.publicationDAO = new PublicationDAO();
        this.socialDAO = new SocialDAO();
        this.evenementDAO = new EvenementDAO();
        this.mediaStorageService = new MediaStorageService();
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

        MediaStorageService.SavedMedia savedMedia = null;
        if (hasFile) {
            try (InputStream in = mediaPart.getInputStream()) {
                savedMedia = mediaStorageService.savePublicationMedia(
                        currentUser.getIdUtilisateur(),
                        mediaPart.getSubmittedFileName(),
                        mediaPart.getContentType(),
                        mediaPart.getSize(),
                        in);
            } catch (AuthException ex) {
                if (session != null) {
                    session.setAttribute("feedError", ex.getMessage());
                }
                return;
            }
        }

        String finalContent = hasText
                ? contenu.trim()
                : "A partagé un fichier : " + savedMedia.originalName();
        publicationDAO.createPublicationWithMedia(
                currentUser.getIdUtilisateur(),
                finalContent,
                visibilite,
                savedMedia != null ? savedMedia.originalName() : null,
                savedMedia != null ? savedMedia.storedUrl() : null,
                savedMedia != null ? savedMedia.contentType() : null,
                savedMedia != null ? savedMedia.sizeBytes() : null);

        if (session != null) {
            session.setAttribute("feedFlash", "Votre publication a été enregistrée.");
        }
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
