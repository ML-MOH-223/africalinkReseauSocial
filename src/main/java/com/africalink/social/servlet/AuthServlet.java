package com.africalink.social.servlet;

import com.africalink.social.model.ProfilSocial;
import com.africalink.social.model.Utilisateur;
import com.africalink.social.service.AuthException;
import com.africalink.social.service.AuthService;
import com.africalink.social.service.CsrfTokenManager;
import com.africalink.social.service.ProfilService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servlet d'authentification (connexion, inscription, déconnexion) connecté à MySQL via AuthService.
 */
@WebServlet(
        name = "AuthServlet",
        urlPatterns = {"", "/accueil", "/a-propos", "/login", "/register", "/inscription", "/logout"}
)
public class AuthServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(AuthServlet.class.getName());

    private static final String LANDING_VIEW = "/WEB-INF/views/accueil.jsp";
    private static final String ABOUT_VIEW = "/WEB-INF/views/a-propos.jsp";
    private static final String LOGIN_VIEW = "/WEB-INF/views/login.jsp";
    private static final String REGISTER_VIEW = "/WEB-INF/views/register.jsp";
    private static final String HOME_URL = "/fil";
    private static final String SESSION_USER_KEY = "utilisateur";

    private AuthService authService;
    private ProfilService profilService;

    @Override
    public void init() {
        this.authService = new AuthService();
        this.profilService = new ProfilService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();

        if ("/logout".equals(path)) {
            // La déconnexion se fait uniquement en POST protégé par CSRF
            response.sendRedirect(request.getContextPath() + (isAuthenticated(request) ? HOME_URL : "/login"));
            return;
        }

        if ("/accueil".equals(path)) {
            renderView(request, response, "accueil", "AfricaLink-Social — Ensemble pour un impact durable", LANDING_VIEW);
            return;
        }

        if ("/a-propos".equals(path)) {
            renderView(request, response, "apropos", "À propos — AfricaLink-Social", ABOUT_VIEW);
            return;
        }

        if (isAuthenticated(request)) {
            response.sendRedirect(request.getContextPath() + HOME_URL);
            return;
        }

        if ("/logout".equals(path)) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        if ("/register".equals(path) || "/inscription".equals(path)) {
            renderView(request, response, "register", "Créer un compte — AfricaLink-Social", REGISTER_VIEW);
            return;
        }

        if (path == null || path.isEmpty() || "/".equals(path)) {
            renderView(request, response, "accueil", "AfricaLink-Social — Ensemble pour un impact durable", LANDING_VIEW);
            return;
        }

        renderView(request, response, "login", "Connexion — AfricaLink-Social", LOGIN_VIEW);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String path = request.getServletPath();

        if ("/logout".equals(path)) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        if ("/register".equals(path) || "/inscription".equals(path)) {
            handleRegister(request, response);
            return;
        }

        handleLogin(request, response);
    }

    private void handleLogin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = trimParam(request, "email");
        String password = request.getParameter("password");

        request.setAttribute("emailValue", email);

        try {
            Utilisateur utilisateur = authService.connecter(email, password);
            openAuthenticatedSession(request, utilisateur);
            response.sendRedirect(request.getContextPath() + HOME_URL);
        } catch (AuthException ex) {
            request.setAttribute("errorMessage", ex.getMessage());
            renderView(request, response, "login", "Connexion — AfricaLink-Social", LOGIN_VIEW);
        } catch (RuntimeException ex) {
            LOGGER.log(Level.SEVERE, "Erreur technique lors de la connexion", ex);
            request.setAttribute("errorMessage",
                    "Service temporairement indisponible. Vérifiez la connexion à la base de données.");
            renderView(request, response, "login", "Connexion — AfricaLink-Social", LOGIN_VIEW);
        }
    }

    private void handleRegister(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String prenom = trimParam(request, "prenom");
        String nom = trimParam(request, "nom");
        String email = trimParam(request, "email");
        String password = request.getParameter("password");
        String telephone = trimParam(request, "telephone");
        String pays = trimParam(request, "pays");
        String ville = trimParam(request, "ville");
        boolean acceptTerms = request.getParameter("acceptTerms") != null;

        request.setAttribute("prenomValue", prenom);
        request.setAttribute("nomValue", nom);
        request.setAttribute("emailValue", email);
        request.setAttribute("telephoneValue", telephone);
        request.setAttribute("paysValue", pays);
        request.setAttribute("villeValue", ville);
        request.setAttribute("acceptTermsChecked", acceptTerms);

        try {
            Utilisateur utilisateur = authService.inscrire(
                    prenom, nom, email, password, telephone, pays, ville, acceptTerms);
            openAuthenticatedSession(request, utilisateur);
            response.sendRedirect(request.getContextPath() + HOME_URL);
        } catch (AuthException ex) {
            request.setAttribute("errorMessage", ex.getMessage());
            renderView(request, response, "register", "Créer un compte — AfricaLink-Social", REGISTER_VIEW);
        } catch (RuntimeException ex) {
            LOGGER.log(Level.SEVERE, "Erreur technique lors de l'inscription", ex);
            request.setAttribute("errorMessage",
                    "Impossible de créer le compte pour le moment. Vérifiez la connexion à la base de données.");
            renderView(request, response, "register", "Créer un compte — AfricaLink-Social", REGISTER_VIEW);
        }
    }

    private void openAuthenticatedSession(HttpServletRequest request, Utilisateur utilisateur) {
        HttpSession existing = request.getSession(false);
        if (existing != null) {
            existing.invalidate();
        }
        HttpSession session = request.getSession(true);
        session.setAttribute(CsrfTokenManager.SESSION_ATTR, CsrfTokenManager.generateToken());
        session.setAttribute(SESSION_USER_KEY, utilisateur);
        session.setAttribute("userFullName", utilisateur.getNomComplet());
        session.setAttribute("userInitials", utilisateur.getInitiales());
        session.setAttribute("userEmail", utilisateur.getEmail());
        session.setAttribute("userCountry",
                utilisateur.getPays() != null ? utilisateur.getPays() : "");
        session.setAttribute("userCity",
                utilisateur.getVille() != null ? utilisateur.getVille() : "");
        session.setAttribute("userHandle", deriveHandle(utilisateur));
        try {
            ProfilSocial profil = profilService.findOrCreateProfil(utilisateur);
            if (profil.getPseudo() != null && !profil.getPseudo().isBlank()) {
                session.setAttribute("userHandle", ProfilService.formatHandle(profil.getPseudo()));
            }
            session.setAttribute("userPhotoUrl", profil.getPhotoProfil());
        } catch (RuntimeException ignored) {
            // La photo sera chargée sur la page profil si indisponible
        }
    }

    private static String deriveHandle(Utilisateur utilisateur) {
        String prenom = utilisateur.getPrenom() == null ? "" : utilisateur.getPrenom().trim().toLowerCase();
        String nom = utilisateur.getNom() == null ? "" : utilisateur.getNom().trim().toLowerCase();
        String cleanPrenom = prenom.replaceAll("[^a-z0-9]", "");
        String cleanNom = nom.replaceAll("[^a-z0-9]", "");
        if (!cleanPrenom.isEmpty() && !cleanNom.isEmpty()) {
            return "@" + cleanPrenom + "_" + cleanNom.charAt(0);
        }
        return !cleanPrenom.isEmpty() ? "@" + cleanPrenom : "@membre";
    }

    private static boolean isAuthenticated(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && session.getAttribute(SESSION_USER_KEY) != null;
    }

    private void renderView(HttpServletRequest request, HttpServletResponse response,
                            String activePage, String pageTitle, String viewPath)
            throws ServletException, IOException {
        request.setAttribute("activePage", activePage);
        request.setAttribute("pageTitle", pageTitle);
        request.getRequestDispatcher(viewPath).forward(request, response);
    }

    private static String trimParam(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? "" : value.trim();
    }
}
