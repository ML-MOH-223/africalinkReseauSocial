<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${not empty pageTitle ? pageTitle : 'À propos — AfricaLink-Social'}" /></title>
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
            <a href="${pageContext.request.contextPath}/accueil" class="landing-nav-link">Accueil</a>
            <a href="${pageContext.request.contextPath}/a-propos" class="landing-nav-link is-current">À propos</a>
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

<main class="about-main">
    <!-- Section Intro -->
    <section class="about-hero">
        <div class="landing-container about-hero-inner anim-stagger anim-delay-1">
            <span class="about-pill">Notre mission</span>
            <h1 class="about-title">
                Connecter l'Afrique et sa diaspora pour un <span class="text-orange">impact durable</span>
            </h1>
            <p class="about-lead">
                <strong>AfricaLink-Social</strong> est né d'une conviction simple : chaque parcours d'études,
                d'expatriation ou d'entrepreneuriat devient plus fort lorsqu'il s'appuie sur une communauté
                bienveillante, solidaire et engagée.
            </p>
        </div>
    </section>

    <!-- Les 3 piliers -->
    <section class="about-pillars">
        <div class="landing-container">
            <div class="pillars-grid">
                <article class="pillar-card anim-stagger anim-delay-2">
                    <div class="pillar-icon" aria-hidden="true">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>
                        </svg>
                    </div>
                    <h2>Entraide &amp; Expériences</h2>
                    <p>
                        Partagez vos conseils pratiques sur le logement, les démarches administratives,
                        les études et la vie professionnelle grâce à un fil d'actualité vivant et ouvert.
                    </p>
                </article>

                <article class="pillar-card anim-stagger anim-delay-3">
                    <div class="pillar-icon" aria-hidden="true">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round">
                            <circle cx="9" cy="8" r="3"/>
                            <circle cx="16.5" cy="9.5" r="2.5"/>
                            <path d="M3 19c1.2-3 3.4-4.5 6-4.5s4.8 1.5 6 4.5"/>
                            <path d="M15.5 14.8c2 .3 3.7 1.6 4.5 4.2"/>
                        </svg>
                    </div>
                    <h2>Groupes thématiques</h2>
                    <p>
                        Rejoignez ou créez des groupes par pays, par ville ou par domaine d'activité
                        pour collaborer, échanger des opportunités et bâtir un réseau solide.
                    </p>
                </article>

                <article class="pillar-card anim-stagger anim-delay-4">
                    <div class="pillar-icon" aria-hidden="true">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round">
                            <rect x="3" y="5" width="18" height="16" rx="2"/>
                            <path d="M16 3v4M8 3v4M3 10h18"/>
                        </svg>
                    </div>
                    <h2>Événements de la diaspora</h2>
                    <p>
                        Découvrez les rencontres locales, webinaires d'orientation et forums culturels
                        près de chez vous ou en ligne, et inscrivez-vous en un clic.
                    </p>
                </article>
            </div>
        </div>
    </section>

    <!-- Bandeau valeurs & engagement -->
    <section class="about-band">
        <div class="landing-container about-band-inner">
            <div class="band-metric">
                <strong>54</strong>
                <span>Pays africains &amp; diaspora connectés</span>
            </div>
            <div class="band-metric">
                <strong>100 %</strong>
                <span>Gratuit, ouvert et collaboratif</span>
            </div>
            <div class="band-metric">
                <strong>Sécurisé</strong>
                <span>Mots de passe hachés (BCrypt) &amp; vie privée respectée</span>
            </div>
        </div>
    </section>

    <!-- Appel à l'action -->
    <section class="about-cta-section">
        <div class="landing-container about-cta-box">
            <div>
                <h2>Prêt à faire partie de l'aventure ?</h2>
                <p>Créez votre profil en quelques instants et commencez à échanger avec la communauté.</p>
            </div>
            <div class="about-cta-actions">
                <c:choose>
                    <c:when test="${not empty sessionScope.utilisateur}">
                        <a href="${pageContext.request.contextPath}/fil" class="landing-cta-pill">
                            ACCÉDER AU FIL
                        </a>
                    </c:when>
                    <c:otherwise>
                        <a href="${pageContext.request.contextPath}/register" class="landing-cta-pill">
                            CRÉER UN COMPTE
                        </a>
                        <a href="${pageContext.request.contextPath}/login" class="landing-cta-secondary">
                            Se connecter
                        </a>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </section>
</main>

<footer class="site-footer">
    <div class="container footer-inner">
        <p class="footer-copy">
            &copy; <c:out value="${currentYear}" /> <strong>AfricaLink-Social</strong> — Ensemble pour un impact durable.
        </p>
        <nav class="footer-links" aria-label="Liens informatifs">
            <a href="${pageContext.request.contextPath}/accueil">Accueil</a>
            <a href="${pageContext.request.contextPath}/a-propos">À propos</a>
            <a href="${pageContext.request.contextPath}/login">Connexion</a>
        </nav>
    </div>
</footer>

<script src="${pageContext.request.contextPath}/assets/js/validation.js?v=21" defer></script>
</body>
</html>
