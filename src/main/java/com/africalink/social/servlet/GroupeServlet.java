package com.africalink.social.servlet;

import com.africalink.social.dao.GroupeDAO;
import com.africalink.social.model.Utilisateur;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Servlet des Groupes (/groupes) connecté aux tables groupes et membres_groupes.
 */
@WebServlet(name = "GroupeServlet", urlPatterns = {"/groupes"})
public class GroupeServlet extends HttpServlet {

    private static final String GROUPS_VIEW = "/WEB-INF/views/groupes.jsp";

    private GroupeDAO groupeDAO;

    @Override
    public void init() {
        this.groupeDAO = new GroupeDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Utilisateur currentUser = (Utilisateur) request.getSession(false).getAttribute("utilisateur");
        request.setAttribute("groupes", groupeDAO.findAllGroups(currentUser.getIdUtilisateur()));
        request.setAttribute("activePage", "groupes");
        request.setAttribute("pageTitle", "Groupes — AfricaLink-Social");
        request.getRequestDispatcher(GROUPS_VIEW).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        Utilisateur currentUser = (Utilisateur) session.getAttribute("utilisateur");
        String action = request.getParameter("action");

        if ("toggle".equals(action)) {
            Integer groupId = parseInt(request.getParameter("groupId"));
            if (groupId != null) {
                groupeDAO.toggleMembership(groupId, currentUser.getIdUtilisateur());
            }
        } else {
            String nom = request.getParameter("nom");
            String description = request.getParameter("description");
            String visibilite = request.getParameter("visibilite");
            if (nom != null && !nom.trim().isEmpty()) {
                groupeDAO.createGroup(currentUser.getIdUtilisateur(), nom, description, visibilite);
                session.setAttribute("groupFlash", "Groupe « " + nom.trim() + " » créé avec succès.");
            } else {
                session.setAttribute("groupError", "Le nom du groupe est obligatoire.");
            }
        }

        response.sendRedirect(request.getContextPath() + "/groupes");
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
