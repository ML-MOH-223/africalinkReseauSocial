package com.africalink.social.servlet;

import com.africalink.social.dao.EvenementDAO;
import com.africalink.social.dao.GroupeDAO;
import com.africalink.social.dao.PublicationDAO;
import com.africalink.social.dao.SocialDAO;
import com.africalink.social.model.ProfilSocial;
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
import java.nio.file.StandardCopyOption;
import java.util.Map;

/**
 * Servlet du Profil social (/profil) gérant l'affichage, la modification
 * des informations et le changement de photo de profil (`photo_profil`).
 */
@WebServlet(name = "ProfilServlet", urlPatterns = {"/profil", "/profil/*"})
@MultipartConfig(
        maxFileSize = 5 * 1024 * 1024,
        maxRequestSize = 6 * 1024 * 1024
)
public class ProfilServlet extends HttpServlet {

    private static final String PROFILE_VIEW = "/WEB-INF/views/profil.jsp";
    private static final Map<String, String> ALLOWED_MIME_EXT = Map.of(
            "image/jpeg", ".jpg",
            "image/jpg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp",
            "image/gif", ".gif"
    );

    private SocialDAO socialDAO;
    private PublicationDAO publicationDAO;
    private GroupeDAO groupeDAO;
    private EvenementDAO evenementDAO;

    @Override
    public void init() {
        this.socialDAO = new SocialDAO();
        this.publicationDAO = new PublicationDAO();
        this.groupeDAO = new GroupeDAO();
        this.evenementDAO = new EvenementDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        Utilisateur currentUser = (Utilisateur) session.getAttribute("utilisateur");
        Integer uid = currentUser.getIdUtilisateur();

        ProfilSocial profil = socialDAO.findOrCreateProfil(currentUser);
        String handle = profil.getPseudo().startsWith("@") ? profil.getPseudo() : "@" + profil.getPseudo();
        session.setAttribute("userHandle", handle);
        session.setAttribute("userBio", profil.getBiographie() != null ? profil.getBiographie() : "");
        session.setAttribute("userPhotoUrl", profil.getPhotoProfil());
        if (profil.getPaysAffiche() != null && !profil.getPaysAffiche().isBlank()) {
            session.setAttribute("userCountry", profil.getPaysAffiche());
        }

        request.setAttribute("profilSocial", profil);
        request.setAttribute("publicationsCount", publicationDAO.countByAuthor(uid));
        request.setAttribute("followersCount", socialDAO.countFollowers(uid));
        request.setAttribute("followingCount", socialDAO.countFollowing(uid));
        request.setAttribute("userPublications", publicationDAO.findByAuthor(uid, uid));
        request.setAttribute("userGroups", groupeDAO.findUserGroups(uid));
        request.setAttribute("userEvents", evenementDAO.findUserEvents(uid));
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

        String action = request.getParameter("action");
        if ("uploadPhoto".equals(action)) {
            handlePhotoUpload(request, session, currentUser);
            response.sendRedirect(request.getContextPath() + "/profil");
            return;
        }

        String prenom = request.getParameter("prenom");
        String nom = request.getParameter("nom");
        String pseudo = request.getParameter("handle");
        String country = request.getParameter("country");
        String bio = request.getParameter("bio");

        Utilisateur updated = socialDAO.updateProfil(
                currentUser.getIdUtilisateur(), prenom, nom, pseudo, country, bio);

        session.setAttribute("utilisateur", updated);
        session.setAttribute("userFullName", updated.getNomComplet());
        session.setAttribute("userInitials", updated.getInitiales());
        session.setAttribute("userCountry", updated.getPays() != null ? updated.getPays() : "");

        // Permet aussi de changer la photo directement depuis le formulaire Modifier le profil
        if (request.getContentType() != null && request.getContentType().toLowerCase().startsWith("multipart/")) {
            Part photoPart = request.getPart("photoFile");
            if (photoPart != null && photoPart.getSize() > 0) {
                saveUploadedPhoto(photoPart, session, currentUser);
            }
        }

        if (session.getAttribute("profileError") == null) {
            session.setAttribute("profileFlash", "Profil mis à jour et enregistré en base de données.");
        }

        response.sendRedirect(request.getContextPath() + "/profil");
    }

    private void handlePhotoUpload(HttpServletRequest request, HttpSession session, Utilisateur currentUser)
            throws ServletException, IOException {
        Part photoPart = request.getPart("photoFile");
        if (photoPart == null || photoPart.getSize() == 0) {
            session.setAttribute("profileError", "Veuillez sélectionner une image (JPG, PNG, WEBP ou GIF).");
            return;
        }
        if (saveUploadedPhoto(photoPart, session, currentUser)) {
            session.setAttribute("profileFlash", "Votre photo de profil a été mise à jour.");
        }
    }

    private boolean saveUploadedPhoto(Part photoPart, HttpSession session, Utilisateur currentUser)
            throws IOException {
        String contentType = photoPart.getContentType();
        String ext = contentType == null ? null : ALLOWED_MIME_EXT.get(contentType.toLowerCase());
        if (ext == null) {
            session.setAttribute("profileError", "Format non pris en charge. Utilisez une image JPG, PNG, WEBP ou GIF.");
            return false;
        }

        Files.createDirectories(AvatarServlet.AVATAR_DIR);
        String filename = "avatar_" + currentUser.getIdUtilisateur() + "_" + System.currentTimeMillis() + ext;
        Path destination = AvatarServlet.AVATAR_DIR.resolve(filename);

        try (InputStream in = photoPart.getInputStream()) {
            Files.copy(in, destination, StandardCopyOption.REPLACE_EXISTING);
        }

        String photoUrl = "/media/avatars/" + filename;
        socialDAO.updatePhotoProfil(currentUser.getIdUtilisateur(), photoUrl);
        session.setAttribute("userPhotoUrl", photoUrl);
        return true;
    }
}
