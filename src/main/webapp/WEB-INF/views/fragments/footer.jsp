<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
</main>
<footer class="site-footer">
    <div class="container footer-inner">
        <p class="footer-copy">
            &copy; <c:out value="${currentYear}" /> <strong>AfricaLink-Social</strong> — Ensemble pour un impact durable.
        </p>
        <nav class="footer-links" aria-label="Liens informatifs">
            <a href="${pageContext.request.contextPath}/a-propos">À propos</a>
            <a href="#confidentialite">Confidentialité</a>
            <a href="#conditions">Conditions d'utilisation</a>
        </nav>
    </div>
</footer>
<script src="${pageContext.request.contextPath}/assets/js/validation.js?v=23" defer></script>
<c:if test="${activePage == 'fil' || activePage == 'profil' || activePage == 'groupes' || activePage == 'evenements'}">
    <script src="${pageContext.request.contextPath}/assets/js/feed.js?v=23" defer></script>
</c:if>
</body>
</html>
