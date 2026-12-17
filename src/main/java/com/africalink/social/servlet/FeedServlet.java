package com.africalink.social.servlet;

import com.africalink.social.model.Utilisateur;
import com.africalink.social.service.BusinessException;
import com.africalink.social.service.FeedService;
import com.africalink.social.service.MediaStorageService;
import com.africalink.social.service.ProfilService;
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
 * Contrôleur du Fil d'actualité (/fil, /feed).
 * Délègue toute la logique métier, la visibilité et l'upload à {@link FeedService} et {@link ProfilService}.
 */
@WebServlet(name = "FeedServlet", urlPatterns = {"/fil", "/feed"})
@MultipartConfig(
        maxFileSize = 25 * 1024 * 1024,
        maxRequestSize = 30 * 1024 * 1024
)
public class FeedServlet extends HttpServlet {

    private static final String FEED_VIEW = "/WEB-INF/views/fil.jsp";

    private FeedService feedService;
    private ProfilService profilService;

    @Override
    public void init() {
        this.feedService = new FeedService();
        this.profilService = new ProfilService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Utilisateur currentUser = getCurrentUser(request);
        FeedService.FeedData data = feedService.loadFeed(currentUser.getIdUtilisateur(), request.getParameter("q"));

        request.setAttribute("publications", data.publications());
        request.setAttribute("suggestions", data.suggestions());
        request.setAttribute("upcomingEvents", data.upcomingEvents());
        request.setAttribute("searchQuery", data.searchQuery());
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

        String action;
        String returnTo;
        try {
            action = request.getParameter("action");
            returnTo = request.getParameter("returnTo");
        } catch (IllegalStateException ex) {
            if (session != null) {
                session.setAttribute("feedError", MediaStorageService.ERROR_MEDIA_TOO_LARGE);
            }
            response.sendRedirect(request.getContextPath() + "/fil");
            return;
        }

        if (action == null || action.isBlank()) {
            action = "publish";
        }

        String flashAttr = "/profil".equals(returnTo) ? "profileFlash" : "feedFlash";
        String errorAttr = "/profil".equals(returnTo) ? "profileError" : "feedError";

        switch (action) {
            case "react" -> {
                try {
                    feedService.toggleReaction(currentUser.getIdUtilisateur(), request.getParameter("publicationId"));
                } catch (BusinessException ex) {
                    setSessionMessage(session, errorAttr, ex.getMessage());
                }
            }
            case "comment" -> {
                try {
                    feedService.addComment(
                            currentUser.getIdUtilisateur(),
                            request.getParameter("publicationId"),
                            request.getParameter("contenu"));
                } catch (BusinessException ex) {
                    setSessionMessage(session, errorAttr, ex.getMessage());
                }
            }
            case "report" -> {
                try {
                    feedService.reportPublication(
                            currentUser.getIdUtilisateur(),
                            request.getParameter("publicationId"),
                            "Contenu inapproprié");
                    setSessionMessage(session, flashAttr, "Signalement enregistré en base de données.");
                } catch (BusinessException ex) {
                    setSessionMessage(session, errorAttr, ex.getMessage());
                }
            }
            case "follow" -> {
                try {
                    profilService.toggleFollow(currentUser.getIdUtilisateur(), request.getParameter("targetUserId"));
                } catch (BusinessException ex) {
                    setSessionMessage(session, errorAttr, ex.getMessage());
                }
            }
            case "update" -> {
                boolean updated = feedService.updatePublication(
                        currentUser.getIdUtilisateur(),
                        request.getParameter("publicationId"),
                        request.getParameter("contenu"),
                        request.getParameter("visibilite"));
                if (updated) {
                    setSessionMessage(session, flashAttr, "Publication modifiée avec succès.");
                }
            }
            case "delete" -> {
                boolean deleted = feedService.deletePublication(
                        currentUser.getIdUtilisateur(),
                        request.getParameter("publicationId"));
                if (deleted) {
                    setSessionMessage(session, flashAttr, "Publication supprimée.");
                }
            }
            default -> handlePublish(request, session, currentUser);
        }

        if ("/profil".equals(returnTo)) {
            response.sendRedirect(request.getContextPath() + "/profil");
        } else {
            response.sendRedirect(request.getContextPath() + "/fil");
        }
    }

    private void handlePublish(HttpServletRequest request, HttpSession session, Utilisateur currentUser)
            throws ServletException, IOException {
        Part mediaPart = null;
        if (request.getContentType() != null && request.getContentType().toLowerCase().startsWith("multipart/")) {
            try {
                mediaPart = request.getPart("mediaFile");
            } catch (IllegalStateException ex) {
                setSessionMessage(session, "feedError", MediaStorageService.ERROR_MEDIA_TOO_LARGE);
                return;
            }
        }

        try {
            if (mediaPart != null && mediaPart.getSize() > 0) {
                try (InputStream in = mediaPart.getInputStream()) {
                    FeedService.MediaUpload upload = new FeedService.MediaUpload(
                            mediaPart.getSubmittedFileName(),
                            mediaPart.getContentType(),
                            mediaPart.getSize(),
                            in);
                    feedService.publish(
                            currentUser.getIdUtilisateur(),
                            request.getParameter("contenu"),
                            request.getParameter("visibilite"),
                            upload);
                }
            } else {
                feedService.publish(
                        currentUser.getIdUtilisateur(),
                        request.getParameter("contenu"),
                        request.getParameter("visibilite"),
                        null);
            }
            setSessionMessage(session, "feedFlash", "Votre publication a été enregistrée.");
        } catch (BusinessException ex) {
            setSessionMessage(session, "feedError", ex.getMessage());
        }
    }

    private static void setSessionMessage(HttpSession session, String key, String value) {
        if (session != null) {
            session.setAttribute(key, value);
        }
    }

    private static Utilisateur getCurrentUser(HttpServletRequest request) {
        return (Utilisateur) request.getSession(false).getAttribute("utilisateur");
    }
}
