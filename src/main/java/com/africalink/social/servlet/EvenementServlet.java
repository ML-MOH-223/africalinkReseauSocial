package com.africalink.social.servlet;

import com.africalink.social.model.Utilisateur;
import com.africalink.social.service.BusinessException;
import com.africalink.social.service.EvenementService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Contrôleur des Événements (/evenements).
 * Reçoit les requêtes HTTP, délègue la logique métier à {@link EvenementService} et choisit la vue.
 */
@WebServlet(name = "EvenementServlet", urlPatterns = {"/evenements"})
public class EvenementServlet extends HttpServlet {

    private static final String EVENTS_VIEW = "/WEB-INF/views/evenements.jsp";

    private EvenementService evenementService;

    @Override
    public void init() {
        this.evenementService = new EvenementService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Utilisateur currentUser = (Utilisateur) request.getSession(false).getAttribute("utilisateur");
        request.setAttribute("evenements", evenementService.listAllEvents(currentUser.getIdUtilisateur()));
        request.setAttribute("activePage", "evenements");
        request.setAttribute("pageTitle", "Événements — AfricaLink-Social");
        request.getRequestDispatcher(EVENTS_VIEW).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        Utilisateur currentUser = (Utilisateur) session.getAttribute("utilisateur");
        String action = request.getParameter("action");

        if ("toggle".equals(action)) {
            Integer eventId = parseInt(request.getParameter("eventId"));
            evenementService.toggleParticipation(eventId, currentUser.getIdUtilisateur());
        } else {
            try {
                String nom = evenementService.createEvent(
                        currentUser.getIdUtilisateur(),
                        request.getParameter("nom"),
                        request.getParameter("description"),
                        request.getParameter("lieu"),
                        request.getParameter("lienEnLigne"),
                        request.getParameter("debut"),
                        request.getParameter("fin"));
                session.setAttribute("eventFlash", "Événement « " + nom + " » publié en base de données.");
            } catch (BusinessException ex) {
                session.setAttribute("eventError", ex.getMessage());
            }
        }

        response.sendRedirect(request.getContextPath() + "/evenements");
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
