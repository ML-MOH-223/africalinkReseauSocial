package com.africalink.social.filter;

import com.africalink.social.service.CsrfTokenManager;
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
import java.util.Set;

/**
 * Filtre de protection CSRF sur l'ensemble des requêtes modificatrices (POST, PUT, DELETE, PATCH).
 * - Génère un jeton aléatoire par session pour les pages contenant des formulaires ;
 * - Vérifie le jeton sur chaque POST (y compris multipart sans déclencher le parsing du corps,
 *   ce qui préserve la gestion propre des fichiers trop volumineux) ;
 * - Renvoie 403 Forbidden si le jeton est absent ou invalide.
 */
@WebFilter(filterName = "CsrfFilter", urlPatterns = {"/*"})
public class CsrfFilter implements Filter {

    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS", "TRACE");

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        String path = request.getServletPath();
        if (path != null && (path.startsWith("/assets/") || path.startsWith("/media/"))) {
            chain.doFilter(request, response);
            return;
        }

        String method = request.getMethod();
        if (SAFE_METHODS.contains(method)) {
            ensureSessionToken(request);
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = request.getSession(false);
        String expectedToken = session != null
                ? (String) session.getAttribute(CsrfTokenManager.SESSION_ATTR)
                : null;
        String providedToken = extractProvidedToken(request);

        if (!CsrfTokenManager.isValid(expectedToken, providedToken)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        chain.doFilter(request, response);
    }

    private static void ensureSessionToken(HttpServletRequest request) {
        HttpSession session = request.getSession(true);
        if (session.getAttribute(CsrfTokenManager.SESSION_ATTR) == null) {
            session.setAttribute(CsrfTokenManager.SESSION_ATTR, CsrfTokenManager.generateToken());
        }
    }

    private static String extractProvidedToken(HttpServletRequest request) {
        String headerToken = request.getHeader(CsrfTokenManager.HEADER_NAME);
        if (headerToken != null && !headerToken.isBlank()) {
            return headerToken;
        }

        String contentType = request.getContentType();
        if (contentType != null && contentType.toLowerCase().startsWith("multipart/")) {
            // Pour les formulaires multipart, on lit le jeton depuis la query string afin de ne pas
            // déclencher le parsing du corps avant @MultipartConfig (fichiers volumineux gérés proprement).
            return CsrfTokenManager.extractQueryParam(request.getQueryString(), CsrfTokenManager.PARAM_NAME);
        }

        return request.getParameter(CsrfTokenManager.PARAM_NAME);
    }
}
