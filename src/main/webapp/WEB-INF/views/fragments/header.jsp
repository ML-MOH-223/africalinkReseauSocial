<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="isAppPage" value="${activePage == 'fil' || activePage == 'profil' || activePage == 'groupes' || activePage == 'evenements'}" />
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${not empty pageTitle ? pageTitle : 'AfricaLink-Social'}" /></title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css?v=23">
</head>
<body class="page-wrapper ${isAppPage ? 'is-app-body' : ''}">

<c:if test="${isAppPage}">
    <header class="app-topbar">
        <div class="app-topbar-inner">
            <div class="topbar-left">
                <button type="button"
                        class="sidebar-toggle-btn"
                        id="sidebarToggle"
                        aria-expanded="false"
                        aria-controls="appSidebar"
                        aria-label="Ouvrir le menu">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round">
                        <path d="M4 6h16M4 12h16M4 18h16"/>
                    </svg>
                </button>
                <a href="${pageContext.request.contextPath}/fil" class="topbar-brand" aria-label="Accueil AfricaLink Social">
                    <jsp:include page="/WEB-INF/views/fragments/brand-logo.jsp">
                        <jsp:param name="theme" value="dark" />
                        <jsp:param name="tagline" value="false" />
                    </jsp:include>
                </a>
            </div>

            <div class="topbar-search">
                <span class="search-icon" aria-hidden="true">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <circle cx="11" cy="11" r="7"/>
                        <path d="M20 20l-3.5-3.5"/>
                    </svg>
                </span>
                <input type="search"
                       id="feedSearchInput"
                       placeholder="Rechercher un membre, un groupe..."
                       aria-label="Rechercher un membre, un groupe">
            </div>

            <div class="topbar-right">
                <div class="user-menu-wrap">
                    <button type="button"
                            class="user-avatar-btn"
                            id="userMenuBtn"
                            aria-expanded="false"
                            aria-haspopup="true"
                            title="<c:out value='${sessionScope.userFullName}' />">
                        <c:choose>
                            <c:when test="${not empty sessionScope.userPhotoUrl}">
                                <img src="${pageContext.request.contextPath}${sessionScope.userPhotoUrl}"
                                     alt="Photo de profil"
                                     class="avatar-img">
                            </c:when>
                            <c:otherwise>
                                <c:out value="${not empty sessionScope.userInitials ? sessionScope.userInitials : 'AD'}" />
                            </c:otherwise>
                        </c:choose>
                    </button>
                    <div class="user-dropdown is-hidden" id="userDropdown" role="menu">
                        <div class="user-dropdown-header">
                            <strong><c:out value="${not empty sessionScope.userFullName ? sessionScope.userFullName : 'Aminata Diallo'}" /></strong>
                            <span><c:out value="${sessionScope.userEmail}" /></span>
                        </div>
                        <a href="${pageContext.request.contextPath}/profil" class="user-dropdown-item" role="menuitem">
                            Mon profil
                        </a>
                        <form action="${pageContext.request.contextPath}/logout" method="post" class="logout-form">
                            <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                            <button type="submit" class="user-dropdown-logout logout-btn-reset" role="menuitem">
                                Se déconnecter
                            </button>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    </header>
</c:if>

<main class="main-content">
