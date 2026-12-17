package com.africalink.social.filter;

import com.africalink.social.service.CsrfTokenManager;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsrfProtectionTest {

    private CsrfFilter filter;

    @BeforeEach
    void setUp() {
        filter = new CsrfFilter();
    }

    @Test
    void generateTokenCreatesUniqueHighEntropyTokens() {
        String t1 = CsrfTokenManager.generateToken();
        String t2 = CsrfTokenManager.generateToken();
        assertNotNull(t1);
        assertTrue(t1.length() >= 40);
        assertNotEquals(t1, t2);
    }

    @Test
    void isValidRejectsMissingBlankOrWrongTokens() {
        String token = CsrfTokenManager.generateToken();
        assertTrue(CsrfTokenManager.isValid(token, token));
        assertFalse(CsrfTokenManager.isValid(token, null));
        assertFalse(CsrfTokenManager.isValid(token, ""));
        assertFalse(CsrfTokenManager.isValid(null, token));
        assertFalse(CsrfTokenManager.isValid(token, token + "x"));
        assertFalse(CsrfTokenManager.isValid(token, token.substring(0, token.length() - 1)));
    }

    @Test
    void extractQueryParamReadsCsrfTokenSafely() {
        assertEquals("abc123", CsrfTokenManager.extractQueryParam("csrfToken=abc123", "csrfToken"));
        assertEquals("xyz_9", CsrfTokenManager.extractQueryParam("a=1&csrfToken=xyz_9&b=2", "csrfToken"));
        assertNull(CsrfTokenManager.extractQueryParam("a=1&b=2", "csrfToken"));
        assertNull(CsrfTokenManager.extractQueryParam(null, "csrfToken"));
    }

    @Test
    void getRequestGeneratesSessionTokenAndContinuesChain() throws Exception {
        Map<String, Object> sessionAttrs = new HashMap<>();
        HttpSession session = mockSession(sessionAttrs);
        AtomicInteger status = new AtomicInteger(200);
        AtomicBoolean chainCalled = new AtomicBoolean(false);

        HttpServletRequest req = mockRequest("GET", "/login", null, null, Map.of(), Map.of(), session, false);
        HttpServletResponse res = mockResponse(status);
        FilterChain chain = (r, s) -> chainCalled.set(true);

        filter.doFilter(req, res, chain);

        assertTrue(chainCalled.get());
        assertEquals(200, status.get());
        assertNotNull(sessionAttrs.get(CsrfTokenManager.SESSION_ATTR));
    }

    @Test
    void postWithoutOrWithWrongTokenReturns403() throws Exception {
        String validToken = CsrfTokenManager.generateToken();
        Map<String, Object> sessionAttrs = new HashMap<>();
        sessionAttrs.put(CsrfTokenManager.SESSION_ATTR, validToken);
        HttpSession session = mockSession(sessionAttrs);

        // Absent
        AtomicInteger statusMissing = new AtomicInteger(200);
        AtomicBoolean chainMissing = new AtomicBoolean(false);
        filter.doFilter(
                mockRequest("POST", "/fil", "application/x-www-form-urlencoded", null, Map.of(), Map.of(), session, false),
                mockResponse(statusMissing),
                (r, s) -> chainMissing.set(true));
        assertEquals(HttpServletResponse.SC_FORBIDDEN, statusMissing.get());
        assertFalse(chainMissing.get());

        // Faux
        AtomicInteger statusWrong = new AtomicInteger(200);
        AtomicBoolean chainWrong = new AtomicBoolean(false);
        filter.doFilter(
                mockRequest("POST", "/logout", "application/x-www-form-urlencoded", null,
                        Map.of("csrfToken", "faux-jeton"), Map.of(), session, false),
                mockResponse(statusWrong),
                (r, s) -> chainWrong.set(true));
        assertEquals(HttpServletResponse.SC_FORBIDDEN, statusWrong.get());
        assertFalse(chainWrong.get());
    }

    @Test
    void postWithValidFormTokenPassesChain() throws Exception {
        String validToken = CsrfTokenManager.generateToken();
        Map<String, Object> sessionAttrs = new HashMap<>();
        sessionAttrs.put(CsrfTokenManager.SESSION_ATTR, validToken);
        HttpSession session = mockSession(sessionAttrs);

        AtomicInteger status = new AtomicInteger(200);
        AtomicBoolean chainCalled = new AtomicBoolean(false);

        filter.doFilter(
                mockRequest("POST", "/groupes", "application/x-www-form-urlencoded", null,
                        Map.of("csrfToken", validToken), Map.of(), session, false),
                mockResponse(status),
                (r, s) -> chainCalled.set(true));

        assertTrue(chainCalled.get());
        assertEquals(200, status.get());
    }

    @Test
    void multipartPostValidatesTokenFromQueryWithoutTouchingMultipartBody() throws Exception {
        String validToken = CsrfTokenManager.generateToken();
        Map<String, Object> sessionAttrs = new HashMap<>();
        sessionAttrs.put(CsrfTokenManager.SESSION_ATTR, validToken);
        HttpSession session = mockSession(sessionAttrs);

        // forbidGetParameter=true simule un corps multipart volumineux dont getParameter() lèverait IllegalStateException
        AtomicInteger statusOk = new AtomicInteger(200);
        AtomicBoolean chainOk = new AtomicBoolean(false);
        filter.doFilter(
                mockRequest("POST", "/fil", "multipart/form-data; boundary=---123",
                        "csrfToken=" + validToken, Map.of(), Map.of(), session, true),
                mockResponse(statusOk),
                (r, s) -> chainOk.set(true));
        assertTrue(chainOk.get());
        assertEquals(200, statusOk.get());

        // Multipart avec mauvais jeton -> 403 sans toucher le corps
        AtomicInteger statusBad = new AtomicInteger(200);
        AtomicBoolean chainBad = new AtomicBoolean(false);
        filter.doFilter(
                mockRequest("POST", "/profil", "multipart/form-data; boundary=---123",
                        "csrfToken=invalide", Map.of(), Map.of(), session, true),
                mockResponse(statusBad),
                (r, s) -> chainBad.set(true));
        assertEquals(HttpServletResponse.SC_FORBIDDEN, statusBad.get());
        assertFalse(chainBad.get());
    }

    private static HttpSession mockSession(Map<String, Object> attrs) {
        return (HttpSession) Proxy.newProxyInstance(
                HttpSession.class.getClassLoader(),
                new Class<?>[]{HttpSession.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getAttribute" -> attrs.get(args[0]);
                    case "setAttribute" -> {
                        attrs.put((String) args[0], args[1]);
                        yield null;
                    }
                    default -> null;
                });
    }

    private static HttpServletRequest mockRequest(String httpMethod, String servletPath,
                                                  String contentType, String queryString,
                                                  Map<String, String> params, Map<String, String> headers,
                                                  HttpSession session, boolean forbidGetParameter) {
        return (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(),
                new Class<?>[]{HttpServletRequest.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getMethod" -> httpMethod;
                    case "getServletPath" -> servletPath;
                    case "getContentType" -> contentType;
                    case "getQueryString" -> queryString;
                    case "getHeader" -> headers.get(args[0]);
                    case "getParameter" -> {
                        if (forbidGetParameter) {
                            throw new IllegalStateException("Multipart body should not be parsed in CsrfFilter");
                        }
                        yield params.get(args[0]);
                    }
                    case "getSession" -> session;
                    default -> null;
                });
    }

    private static HttpServletResponse mockResponse(AtomicInteger statusHolder) {
        return (HttpServletResponse) Proxy.newProxyInstance(
                HttpServletResponse.class.getClassLoader(),
                new Class<?>[]{HttpServletResponse.class},
                (proxy, method, args) -> {
                    if ("sendError".equals(method.getName())) {
                        statusHolder.set((Integer) args[0]);
                    }
                    return null;
                });
    }
}
