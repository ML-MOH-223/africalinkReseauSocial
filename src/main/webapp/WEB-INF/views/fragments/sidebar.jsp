<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<aside class="app-sidebar" id="appSidebar" aria-label="Menu principal">
    <nav class="sidebar-nav">
        <a href="${pageContext.request.contextPath}/fil"
           class="sidebar-link ${activePage == 'fil' ? 'is-active' : ''}">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                <path d="M3 10.5L12 3l9 7.5"/>
                <path d="M5 9.5V20h5v-6h4v6h5V9.5"/>
            </svg>
            <span>Fil d'actualité</span>
        </a>
        <a href="${pageContext.request.contextPath}/profil"
           class="sidebar-link ${activePage == 'profil' ? 'is-active' : ''}">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                <circle cx="12" cy="8" r="4"/>
                <path d="M4 20c1.6-3.8 4.6-5.5 8-5.5s6.4 1.7 8 5.5"/>
            </svg>
            <span>Mon profil</span>
        </a>
        <a href="${pageContext.request.contextPath}/groupes"
           class="sidebar-link ${activePage == 'groupes' ? 'is-active' : ''}">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                <circle cx="9" cy="8" r="3"/>
                <circle cx="16.5" cy="9.5" r="2.5"/>
                <path d="M3 19c1.2-3 3.4-4.5 6-4.5s4.8 1.5 6 4.5"/>
                <path d="M15.5 14.8c2 .3 3.7 1.6 4.5 4.2"/>
            </svg>
            <span>Groupes</span>
        </a>
        <a href="${pageContext.request.contextPath}/evenements"
           class="sidebar-link ${activePage == 'evenements' ? 'is-active' : ''}">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                <rect x="3" y="5" width="18" height="16" rx="2"/>
                <path d="M16 3v4M8 3v4M3 10h18"/>
            </svg>
            <span>Événements</span>
        </a>

        <div class="sidebar-divider" role="separator"></div>

        <form action="${pageContext.request.contextPath}/logout" method="post" class="logout-form">
            <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
            <button type="submit" class="sidebar-link sidebar-link-logout logout-btn-reset">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                    <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/>
                    <path d="M16 17l5-5-5-5M21 12H9"/>
                </svg>
                <span>Déconnexion</span>
            </button>
        </form>
    </nav>
</aside>
