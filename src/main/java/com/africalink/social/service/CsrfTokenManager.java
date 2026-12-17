package com.africalink.social.service;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Génération et validation cryptographique des jetons CSRF par session.
 * Aucune dépendance aux classes HttpServlet* ni HttpSession.
 */
public final class CsrfTokenManager {

    public static final String SESSION_ATTR = "csrfToken";
    public static final String PARAM_NAME = "csrfToken";
    public static final String HEADER_NAME = "X-CSRF-Token";

    private static final int TOKEN_BYTES = 32;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private CsrfTokenManager() {
    }

    /**
     * Génère un jeton aléatoire de 256 bits encodé en Base64 URL-safe sans padding.
     */
    public static String generateToken() {
        byte[] bytes = new byte[TOKEN_BYTES];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /**
     * Compare en temps constant le jeton attendu en session et le jeton reçu.
     */
    public static boolean isValid(String expectedToken, String providedToken) {
        if (expectedToken == null || expectedToken.isBlank()
                || providedToken == null || providedToken.isBlank()) {
            return false;
        }
        return MessageDigest.isEqual(
                expectedToken.getBytes(StandardCharsets.UTF_8),
                providedToken.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Extrait un paramètre de la query string sans déclencher le parsing d'un corps multipart.
     */
    public static String extractQueryParam(String queryString, String paramName) {
        if (queryString == null || queryString.isBlank() || paramName == null || paramName.isBlank()) {
            return null;
        }
        for (String pair : queryString.split("&")) {
            int eq = pair.indexOf('=');
            if (eq <= 0) {
                continue;
            }
            String key = URLDecoder.decode(pair.substring(0, eq), StandardCharsets.UTF_8);
            if (paramName.equals(key)) {
                return URLDecoder.decode(pair.substring(eq + 1), StandardCharsets.UTF_8);
            }
        }
        return null;
    }
}
