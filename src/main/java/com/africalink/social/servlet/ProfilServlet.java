package com.africalink.social.servlet;

import com.africalink.social.model.ProfilSocial;
import com.africalink.social.model.Utilisateur;
import com.africalink.social.service.BusinessException;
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
 * Contrôleur du Profil social (/profil) déléguant toute la logique métier à {@link ProfilService}.
 */
@WebServlet(name = "ProfilServlet", urlPatterns = {"/profil", "/profil/*"})
@MultipartConfig(
        maxFileSize = 5 * 1024 * 1024,
        maxRequestSize = 6 * 1024 * 1024
)
public class ProfilServlet extends HttpServlet {

    private static final String PROFILE_VIEW = "/WEB-INF/views/profil.jsp";

    private ProfilService profilService;

    @Override
    public void init() {
        this.profilService = new ProfilService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        Utilisateur currentUser = (Utilisateur) session.getAttribute("utilisateur");

        ProfilService.ProfileData data = profilService.loadProfile(currentUser);
        ProfilSocial profil = data.profil();

        session.setAttribute("userHandle", data.handle());
        session.setAttribute("userBio", profil.getBiographie() != null ? profil.getBiographie() : "");
        session.setAttribute("userPhotoUrl", profil.getPhotoProfil());
        if (profil.getPaysAffiche() != null && !profil.getPaysAffiche().isBlank()) {
            session.setAttribute("userCountry", profil.getPaysAffiche());
        }

        request.setAttribute("profilSocial", profil);
        request.setAttribute("publicationsCount", data.publicationsCount());
        request.setAttribute("followersCount", data.followersCount());
        request.setAttribute("followingCount", data.followingCount());
        request.setAttribute("userPublications", data.publications());
        request.setAttribute("userGroups", data.groups());
        request.setAttribute("userEvents", data.events());
        request.setAttribute("activePage", "profil");
        request.setAttribute("pageTitle", "Mon profil — AfricaLink-Social");

        request.getRequestDispatcher(PROFILE_VIEW).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        Utilisateur currentUser = (Utilisateur) session.getAttribute("utilisateur");

        String action;
        try {
            action = request.getParameter("action");
        } catch (IllegalStateException ex) {
            session.setAttribute("profileError", MediaStorageService.ERROR_AVATAR_TOO_LARGE);
            response.sendRedirect(request.getContextPath() + "/profil");
            return;
        }
        if ("uploadPhoto".equals(action)) {
            handlePhotoUpload(request, session, currentUser);
            response.sendRedirect(request.getContextPath() + "/profil");
            return;
        }

        try {
            ProfilService.UpdatedProfile updatedProfile = profilService.updateProfil(
                    currentUser.getIdUtilisateur(),
                    request.getParameter("prenom"),
                    request.getParameter("nom"),
                    request.getParameter("handle"),
                    request.getParameter("country"),
                    request.getParameter("bio"));

            Utilisateur updated = updatedProfile.utilisateur();
            session.setAttribute("utilisateur", updated);
            session.setAttribute("userFullName", updated.getNomComplet());
            session.setAttribute("userInitials", updated.getInitiales());
            session.setAttribute("userCountry", updated.getPays() != null ? updated.getPays() : "");
            session.setAttribute("userHandle", updatedProfile.handle());
            session.setAttribute("userBio",
                    updatedProfile.profil().getBiographie() != null ? updatedProfile.profil().getBiographie() : "");

            // Permet aussi de changer la photo directement depuis le formulaire Modifier le profil
            if (request.getContentType() != null && request.getContentType().toLowerCase().startsWith("multipart/")) {
                Part photoPart = extractPhotoPart(request, session);
                if (photoPart != null && photoPart.getSize() > 0) {
                    saveUploadedPhoto(photoPart, session, currentUser);
                }
            }

            if (session.getAttribute("profileError") == null) {
                session.setAttribute("profileFlash", "Profil mis à jour et enregistré en base de données.");
            }
        } catch (BusinessException ex) {
            session.setAttribute("profileError", ex.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/profil");
    }

    private void handlePhotoUpload(HttpServletRequest request, HttpSession session, Utilisateur currentUser)
            throws ServletException, IOException {
        Part photoPart = extractPhotoPart(request, session);
        if (session.getAttribute("profileError") != null) {
            return;
        }
        if (photoPart == null || photoPart.getSize() == 0) {
            session.setAttribute("profileError", "Veuillez sélectionner une image (JPG, PNG, WEBP ou GIF).");
            return;
        }
        if (saveUploadedPhoto(photoPart, session, currentUser)) {
            session.setAttribute("profileFlash", "Votre photo de profil a été mise à jour.");
        }
    }

    private Part extractPhotoPart(HttpServletRequest request, HttpSession session)
            throws ServletException, IOException {
        try {
            return request.getPart("photoFile");
        } catch (IllegalStateException ex) {
            session.setAttribute("profileError", MediaStorageService.ERROR_AVATAR_TOO_LARGE);
            return null;
        }
    }

    private boolean saveUploadedPhoto(Part photoPart, HttpSession session, Utilisateur currentUser)
            throws IOException {
        try (InputStream in = photoPart.getInputStream()) {
            String photoUrl = profilService.updatePhotoProfil(
                    currentUser.getIdUtilisateur(), photoPart.getContentType(), photoPart.getSize(), in);
            session.setAttribute("userPhotoUrl", photoUrl);
            return true;
        } catch (BusinessException ex) {
            session.setAttribute("profileError", ex.getMessage());
            return false;
        }
    }
}
