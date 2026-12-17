package com.africalink.social.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Filtre protégeant les pages privées et les médias utilisateurs :
 * - Redirige vers /login pour les pages HTML si non connecté ;
 * - Renvoie 401 Unauthorized pour /media/* si non connecté.
 */
@WebFilter(
        filterName = "AuthFilter",
        urlPatterns = {
                "/fil", "/feed", "/profil", "/profil/*",
                "/groupes", "/evenements",
                "/media/avatars/*", "/media/files/*"
        }
)
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        HttpSession session = request.getSession(false);
        boolean loggedIn = session != null && session.getAttribute("utilisateur") != null;
        String servletPath = request.getServletPath();
        boolean isMediaRequest = servletPath != null && servletPath.startsWith("/media/");

        if (!loggedIn) {
            if (isMediaRequest) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            } else {
                response.sendRedirect(request.getContextPath() + "/login");
            }
            return;
        }

        if (!isMediaRequest) {
            response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
            response.setHeader("Pragma", "no-cache");
            response.setDateHeader("Expires", 0);
        }

        chain.doFilter(request, response);
    }
}
