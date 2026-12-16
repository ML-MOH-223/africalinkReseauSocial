<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${not empty pageTitle ? pageTitle : 'AfricaLink-Social — Réseau social africain'}" /></title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css?v=21">
</head>
<body class="landing-body">

<header class="landing-header">
    <div class="landing-container landing-header-inner">
        <a href="${pageContext.request.contextPath}/accueil" class="landing-brand" aria-label="Accueil AfricaLink-Social">
            <jsp:include page="/WEB-INF/views/fragments/brand-logo.jsp">
                <jsp:param name="theme" value="light" />
                <jsp:param name="tagline" value="true" />
            </jsp:include>
        </a>

        <button type="button"
                class="landing-nav-toggle"
                id="navToggle"
                aria-expanded="false"
                aria-controls="mainNav"
                aria-label="Ouvrir le menu">
            <span></span>
            <span></span>
            <span></span>
        </button>

        <nav class="landing-nav" id="mainNav" aria-label="Navigation principale">
            <a href="${pageContext.request.contextPath}/a-propos" class="landing-nav-link">À propos</a>
            <a href="${pageContext.request.contextPath}/groupes" class="landing-nav-link">Communauté</a>
            <a href="${pageContext.request.contextPath}/evenements" class="landing-nav-link">Événements</a>
            <c:choose>
                <c:when test="${not empty sessionScope.utilisateur}">
                    <a href="${pageContext.request.contextPath}/fil" class="landing-nav-link landing-nav-signin">
                        Mon fil
                    </a>
                </c:when>
                <c:otherwise>
                    <a href="${pageContext.request.contextPath}/login" class="landing-nav-link landing-nav-signin">
                        Se connecter
                    </a>
                </c:otherwise>
            </c:choose>
        </nav>
    </div>
</header>

<main class="landing-main" id="a-propos">
    <div class="landing-container landing-hero">
        <div class="landing-copy">
            <h1 class="landing-title anim-stagger anim-delay-1">
                <span class="landing-title-strong">AfricaLink</span>
                <span class="landing-title-sub">réseau social</span>
            </h1>

            <p class="landing-desc anim-stagger anim-delay-2">
                Ensemble pour un impact durable. Partagez vos expériences d'expatriation,
                rejoignez des groupes par pays ou centre d'intérêt et participez aux événements
                de la diaspora africaine.
            </p>

            <ul class="landing-highlights anim-stagger anim-delay-3">
                <li>Inscription 100 % gratuite pour toute la communauté</li>
                <li>Fil d'actualité, groupes et événements en temps réel</li>
            </ul>

            <div class="landing-cta-row anim-stagger anim-delay-4">
                <c:choose>
                    <c:when test="${not empty sessionScope.utilisateur}">
                        <a href="${pageContext.request.contextPath}/fil" class="landing-cta-pill">
                            ACCÉDER AU FIL
                        </a>
                    </c:when>
                    <c:otherwise>
                        <a href="${pageContext.request.contextPath}/register" class="landing-cta-pill">
                            S'INSCRIRE
                        </a>
                        <a href="${pageContext.request.contextPath}/login" class="landing-cta-secondary">
                            Se connecter
                        </a>
                    </c:otherwise>
                </c:choose>
            </div>

            <div class="landing-dots" aria-hidden="true">
                <span class="dot is-active"></span>
                <span class="dot"></span>
                <span class="dot"></span>
                <span class="dot"></span>
                <span class="dot"></span>
                <span class="dot"></span>
            </div>
        </div>

        <div class="landing-visual anim-visual-in">
            <div class="landing-visual-glow" aria-hidden="true"></div>
            <img src="${pageContext.request.contextPath}/assets/img/landing-hero.jpg"
                 alt="Illustration de la communauté AfricaLink-Social"
                 class="landing-hero-img anim-float"
                 fetchpriority="high"
                 decoding="async">
        </div>
    </div>
</main>

<script src="${pageContext.request.contextPath}/assets/js/validation.js?v=21" defer></script>
</body>
</html>
