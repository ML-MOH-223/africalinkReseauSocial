<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Session expirée — AfricaLink-Social" scope="request" />
<c:set var="activePage" value="error" scope="request" />
<jsp:include page="/WEB-INF/views/fragments/header.jsp" />

<section class="auth-stage">
    <div class="auth-register-card" style="max-width: 520px; text-align: center;">
        <div class="register-card-top" style="justify-content: center; margin-bottom: 1rem;">
            <a href="${pageContext.request.contextPath}/accueil" class="register-mini-brand" aria-label="Accueil AfricaLink-Social">
                <jsp:include page="/WEB-INF/views/fragments/brand-logo.jsp">
                    <jsp:param name="theme" value="light" />
                    <jsp:param name="tagline" value="false" />
                </jsp:include>
            </a>
        </div>

        <h1 class="form-title" style="margin-bottom: 0.75rem;">Action non autorisée ou session expirée</h1>
        <p style="color: #475569; margin-bottom: 1.5rem; line-height: 1.6;">
            Votre session a peut-être expiré ou la page est restée ouverte trop longtemps.
            Veuillez recharger la page précédente ou vous reconnecter pour continuer.
        </p>

        <div style="display: flex; gap: 0.75rem; justify-content: center; flex-wrap: wrap;">
            <a href="${pageContext.request.contextPath}/fil" class="btn btn-primary">
                Recharger l'application
            </a>
            <a href="${pageContext.request.contextPath}/login" class="btn" style="background: #e2e8f0; color: #0f172a;">
                Se reconnecter
            </a>
        </div>
    </div>
</section>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp" />
