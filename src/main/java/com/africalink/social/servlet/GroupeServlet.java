package com.africalink.social.servlet;

import com.africalink.social.model.Utilisateur;
import com.africalink.social.service.BusinessException;
import com.africalink.social.service.GroupeService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Contrôleur des Groupes (/groupes).
 * Reçoit les requêtes HTTP, délègue la logique métier et les droits à {@link GroupeService}.
 */
@WebServlet(name = "GroupeServlet", urlPatterns = {"/groupes"})
public class GroupeServlet extends HttpServlet {

    private static final String GROUPS_VIEW = "/WEB-INF/views/groupes.jsp";

    private GroupeService groupeService;

    @Override
    public void init() {
        this.groupeService = new GroupeService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Utilisateur currentUser = (Utilisateur) request.getSession(false).getAttribute("utilisateur");
        request.setAttribute("groupes", groupeService.listVisibleGroups(currentUser.getIdUtilisateur()));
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
            try {
                groupeService.toggleMembership(groupId, currentUser.getIdUtilisateur());
            } catch (BusinessException ex) {
                session.setAttribute("groupError", ex.getMessage());
            }
        } else {
            try {
                String nom = groupeService.createGroup(
                        currentUser.getIdUtilisateur(),
                        request.getParameter("nom"),
                        request.getParameter("description"),
                        request.getParameter("visibilite"));
                session.setAttribute("groupFlash", "Groupe « " + nom + " » créé avec succès.");
            } catch (BusinessException ex) {
                session.setAttribute("groupError", ex.getMessage());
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
