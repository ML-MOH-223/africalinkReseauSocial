<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/fragments/header.jsp" />

<section class="auth-stage auth-stage--register">
    <div class="auth-register-card">
        <div class="register-card-top">
            <a href="${pageContext.request.contextPath}/accueil" class="back-home-link">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                    <path d="M19 12H5"/>
                    <path d="M11 18l-6-6 6-6"/>
                </svg>
                <span>Retour à l'accueil</span>
            </a>
            <a href="${pageContext.request.contextPath}/accueil" class="register-mini-brand" aria-label="Accueil AfricaLink-Social">
                <jsp:include page="/WEB-INF/views/fragments/brand-logo.jsp">
                    <jsp:param name="theme" value="light" />
                    <jsp:param name="tagline" value="false" />
                </jsp:include>
            </a>
        </div>
        <h1 class="form-title">Créer un compte</h1>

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

        <form id="registerForm"
              class="auth-form"
              action="${pageContext.request.contextPath}/register"
              method="post"
              novalidate>
            <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">

            <div class="form-row">
                <div class="form-group">
                    <label for="registerPrenom">Prénom</label>
                    <input type="text"
                           id="registerPrenom"
                           name="prenom"
                           value="<c:out value='${prenomValue}' />"
                           placeholder="Aminata"
                           autocomplete="given-name"
                           required>
                    <span class="error-message" id="registerPrenomError" aria-live="polite"></span>
                </div>

                <div class="form-group">
                    <label for="registerNom">Nom</label>
                    <input type="text"
                           id="registerNom"
                           name="nom"
                           value="<c:out value='${nomValue}' />"
                           placeholder="Diallo"
                           autocomplete="family-name"
                           required>
                    <span class="error-message" id="registerNomError" aria-live="polite"></span>
                </div>
            </div>

            <div class="form-group">
                <label for="registerEmail">Adresse e-mail</label>
                <input type="email"
                       id="registerEmail"
                       name="email"
                       value="<c:out value='${emailValue}' />"
                       placeholder="aminata.diallo@exemple.com"
                       autocomplete="email"
                       required>
                <span class="error-message" id="registerEmailError" aria-live="polite"></span>
            </div>

            <div class="form-row">
                <div class="form-group">
                    <label for="registerPassword">Mot de passe</label>
                    <div class="password-wrapper">
                        <input type="password"
                               id="registerPassword"
                               name="password"
                               placeholder="••••••••••"
                               autocomplete="new-password"
                               required>
                        <button type="button"
                                class="toggle-password"
                                data-target="registerPassword"
                                aria-label="Afficher le mot de passe"
                                aria-pressed="false">
                            <svg class="icon-eye" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                                <path d="M2 12s3.5-6 10-6 10 6 10 6-3.5 6-10 6-10-6-10-6z"/>
                                <circle cx="12" cy="12" r="2.8"/>
                            </svg>
                        </button>
                    </div>
                    <span class="error-message" id="registerPasswordError" aria-live="polite"></span>
                </div>

                <div class="form-group">
                    <label for="registerPhone">Téléphone (facultatif)</label>
                    <input type="tel"
                           id="registerPhone"
                           name="telephone"
                           value="<c:out value='${telephoneValue}' />"
                           placeholder="+33 6 00 00 00 00"
                           autocomplete="tel">
                    <span class="error-message" id="registerPhoneError" aria-live="polite"></span>
                </div>
            </div>

            <div class="form-row">
                <div class="form-group">
                    <label for="registerCountry">Pays</label>
                    <input type="text"
                           id="registerCountry"
                           name="pays"
                           value="<c:out value='${paysValue}' />"
                           placeholder="Côte d'Ivoire"
                           autocomplete="country-name"
                           required>
                    <span class="error-message" id="registerCountryError" aria-live="polite"></span>
                </div>

                <div class="form-group">
                    <label for="registerCity">Ville</label>
                    <input type="text"
                           id="registerCity"
                           name="ville"
                           value="<c:out value='${villeValue}' />"
                           placeholder="Lyon"
                           autocomplete="address-level2"
                           required>
                    <span class="error-message" id="registerCityError" aria-live="polite"></span>
                </div>
            </div>

            <div class="form-group terms-group">
                <label class="terms-label" for="registerTerms">
                    <input type="checkbox"
                           id="registerTerms"
                           name="acceptTerms"
                           value="true"
                           <c:if test="${acceptTermsChecked}">checked</c:if>>
                    <span>J'accepte les conditions d'utilisation et la politique de confidentialité</span>
                </label>
                <span class="error-message" id="registerTermsError" aria-live="polite"></span>
            </div>

            <button type="submit" class="btn btn-primary btn-block">Créer mon compte</button>
        </form>

        <div class="auth-divider" role="separator">
            <span>ou</span>
        </div>

        <p class="auth-switch">
            Vous avez déjà un compte ?
            <a href="${pageContext.request.contextPath}/login">Se connecter</a>
        </p>
    </div>
</section>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp" />
