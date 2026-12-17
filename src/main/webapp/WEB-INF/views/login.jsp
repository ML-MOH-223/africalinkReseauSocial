<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/fragments/header.jsp" />

<section class="auth-stage">
    <div class="auth-split-card">
        <aside class="auth-brand-panel">
            <a href="${pageContext.request.contextPath}/accueil" class="panel-brand-link" aria-label="Retour à la page d'accueil">
                <div class="panel-brand-title">
                    <span class="title-white">AfricaLink</span>
                    <span class="title-orange">Social</span>
                </div>
            </a>
            <p class="panel-tagline">Ensemble pour un impact durable</p>

            <ul class="panel-features">
                <li>Partagez vos expériences d'expatriation</li>
                <li>Rejoignez des groupes par pays ou centre d'intérêt</li>
                <li>Participez à des événements de la diaspora</li>
            </ul>
        </aside>

        <div class="auth-form-panel">
            <div class="form-panel-inner">
                <a href="${pageContext.request.contextPath}/accueil" class="back-home-link">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                        <path d="M19 12H5"/>
                        <path d="M11 18l-6-6 6-6"/>
                    </svg>
                    <span>Retour à l'accueil</span>
                </a>
                <h1 class="form-title">Connexion</h1>

                <c:if test="${not empty errorMessage}">
                    <div class="alert alert-error" role="alert">
                        <c:out value="${errorMessage}" />
                    </div>
                </c:if>

                <c:if test="${not empty successMessage}">
                    <div class="alert alert-success" role="status">
                        <c:out value="${successMessage}" />
                    </div>
                </c:if>

                <form id="loginForm"
                      class="auth-form"
                      action="${pageContext.request.contextPath}/login"
                      method="post"
                      novalidate>
                    <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">

                    <div class="form-group">
                        <label for="loginEmail">Adresse e-mail</label>
                        <input type="email"
                               id="loginEmail"
                               name="email"
                               value="<c:out value='${emailValue}' />"
                               placeholder="prenom.nom@exemple.com"
                               autocomplete="email"
                               required>
                        <span class="error-message" id="loginEmailError" aria-live="polite"></span>
                    </div>

                    <div class="form-group">
                        <label for="loginPassword">Mot de passe</label>
                        <div class="password-wrapper">
                            <input type="password"
                                   id="loginPassword"
                                   name="password"
                                   placeholder="••••••••••"
                                   autocomplete="current-password"
                                   required>
                            <button type="button"
                                    class="toggle-password"
                                    data-target="loginPassword"
                                    aria-label="Afficher le mot de passe"
                                    aria-pressed="false">
                                <svg class="icon-eye" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                                    <path d="M2 12s3.5-6 10-6 10 6 10 6-3.5 6-10 6-10-6-10-6z"/>
                                    <circle cx="12" cy="12" r="2.8"/>
                                </svg>
                            </button>
                        </div>
                        <span class="error-message" id="loginPasswordError" aria-live="polite"></span>
                    </div>

                    <button type="submit" class="btn btn-primary btn-block">Se connecter</button>
                </form>

                <div class="auth-divider" role="separator">
                    <span>ou</span>
                </div>

                <p class="auth-switch">
                    Pas encore de compte ?
                    <a href="${pageContext.request.contextPath}/register">Créer un compte</a>
                </p>
            </div>
        </div>
    </div>
</section>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp" />
