<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="logoTheme" value="${param.theme == 'dark' ? 'dark' : 'light'}" />
<c:set var="showTagline" value="${param.tagline == 'true'}" />
<span class="al-logo al-logo--${logoTheme}">
    <svg class="al-logo-emblem" viewBox="0 0 92 72" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
        <defs>
            <linearGradient id="alOrangeGrad_${logoTheme}" x1="0" y1="0" x2="1" y2="1">
                <stop offset="0%" stop-color="#F7941D"/>
                <stop offset="100%" stop-color="#D95D0F"/>
            </linearGradient>
        </defs>
        <!-- Silhouette stylisée du continent africain -->
        <path d="M40 8C34 9 28 13 25 19C22 25 22 31 26 36C29 40 34 42 36 47C38 52 38 59 42 64C45 67 49 66 52 62C55 57 58 51 61 45C64 40 68 35 67 29C66 24 61 21 57 17C53 13 47 7 40 8Z"
              fill="${logoTheme == 'dark' ? '#1E4C9A' : '#03255B'}"/>
        <!-- Bulle de discussion gauche (orange) -->
        <path d="M27 20C16.5 20 8 27.6 8 37C8 41.3 9.8 45.2 12.7 48.2L9.5 55.5L18.4 52.3C21 53.4 23.9 54 27 54C37.5 54 46 46.4 46 37C46 27.6 37.5 20 27 20Z"
              stroke="url(#alOrangeGrad_${logoTheme})" stroke-width="5.5" stroke-linejoin="round" fill="none"/>
        <!-- Bulle de discussion droite (orange) -->
        <path d="M62 8C50.4 8 41 16.3 41 26.5C41 36.7 50.4 45 62 45C65.4 45 68.6 44.3 71.5 43L81 46.5L77.6 38.6C80.9 35.4 83 31.2 83 26.5C83 16.3 73.6 8 62 8Z"
              stroke="url(#alOrangeGrad_${logoTheme})" stroke-width="5.5" stroke-linejoin="round" fill="none"/>
    </svg>
    <span class="al-logo-divider" aria-hidden="true"></span>
    <span class="al-logo-wordmark">
        <span class="al-logo-line1">AfricaLink</span>
        <span class="al-logo-line2">Social</span>
        <c:if test="${showTagline}">
            <span class="al-logo-tagline">Ensemble pour un impact durable</span>
        </c:if>
    </span>
</span>
