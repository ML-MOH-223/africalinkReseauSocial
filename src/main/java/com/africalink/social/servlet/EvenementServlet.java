package com.africalink.social.servlet;

import com.africalink.social.dao.EvenementDAO;
import com.africalink.social.model.Utilisateur;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Servlet des Événements (/evenements) connecté aux tables evenements et participations_evenements.
 */
@WebServlet(name = "EvenementServlet", urlPatterns = {"/evenements"})
public class EvenementServlet extends HttpServlet {

    private static final String EVENTS_VIEW = "/WEB-INF/views/evenements.jsp";
    private static final DateTimeFormatter FR_DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private EvenementDAO evenementDAO;

    @Override
    public void init() {
        this.evenementDAO = new EvenementDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Utilisateur currentUser = (Utilisateur) request.getSession(false).getAttribute("utilisateur");
        request.setAttribute("evenements", evenementDAO.findAllEvents(currentUser.getIdUtilisateur()));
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
            if (eventId != null) {
                evenementDAO.toggleParticipation(eventId, currentUser.getIdUtilisateur());
            }
        } else {
            String nom = trim(request.getParameter("nom"));
            String description = trim(request.getParameter("description"));
            String lieu = trim(request.getParameter("lieu"));
            String lienEnLigne = trim(request.getParameter("lienEnLigne"));
            LocalDateTime debut = parseDateTime(request.getParameter("debut"));
            LocalDateTime fin = parseDateTime(request.getParameter("fin"));

            if (nom.isEmpty()) {
                session.setAttribute("eventError", "Le nom de l'événement est obligatoire.");
            } else if (lieu.isEmpty() && lienEnLigne.isEmpty()) {
                session.setAttribute("eventError", "Indiquez un lieu ou un lien en ligne.");
            } else if (debut == null) {
                session.setAttribute("eventError", "Date de début invalide (format attendu : JJ/MM/AAAA HH:MM).");
            } else if (fin != null && fin.isBefore(debut)) {
                session.setAttribute("eventError", "La date de fin doit être postérieure ou égale à la date de début.");
            } else {
                evenementDAO.createEvent(
                        currentUser.getIdUtilisateur(), nom, description, lieu, lienEnLigne, debut, fin);
                session.setAttribute("eventFlash", "Événement « " + nom + " » publié en base de données.");
            }
        }

        response.sendRedirect(request.getContextPath() + "/evenements");
    }

    private static LocalDateTime parseDateTime(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        String value = raw.trim();
        try {
            return LocalDateTime.parse(value, FR_DATE_TIME);
        } catch (DateTimeParseException ignored) {
            try {
                return LocalDateTime.parse(value);
            } catch (DateTimeParseException ex) {
                return null;
            }
        }
    }

    private static String trim(String raw) {
        return raw == null ? "" : raw.trim();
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
