<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/fragments/header.jsp" />

<div class="app-shell app-shell--events">
    <jsp:include page="/WEB-INF/views/fragments/sidebar.jsp" />

    <!-- Colonne centrale : Liste des groupes -->
    <section class="events-column" aria-label="Liste des groupes">
        <c:if test="${not empty sessionScope.groupFlash}">
            <div class="alert alert-success" role="status">
                <c:out value="${sessionScope.groupFlash}" />
            </div>
            <c:remove var="groupFlash" scope="session" />
        </c:if>

        <c:if test="${not empty sessionScope.groupError}">
            <div class="alert alert-error" role="alert">
                <c:out value="${sessionScope.groupError}" />
            </div>
            <c:remove var="groupError" scope="session" />
        </c:if>

        <div class="events-tabs-bar" role="tablist" aria-label="Filtrer les groupes">
            <button type="button" class="events-tab is-active" role="tab" aria-selected="true" data-groups-filter="all">
                Découvrir
            </button>
            <button type="button" class="events-tab" role="tab" aria-selected="false" data-groups-filter="mine">
                Mes groupes
            </button>
        </div>

        <div class="events-cards-list" id="groupsCardsList">
            <c:forEach var="g" items="${groupes}">
                <article class="feed-card event-row-card group-row-card"
                         data-member="${g.member}"
                         data-searchable="<c:out value='${g.nom} ${g.description} ${g.createurNom}' />">
                    <div class="event-row-left">
                        <div class="event-date-box">
                            <span class="event-day"><c:out value="${g.membresCount}" /></span>
                            <span class="event-month">MBR</span>
                        </div>
                        <div class="event-row-info">
                            <h2><c:out value="${g.nom}" /></h2>
                            <p class="event-meta"><c:out value="${g.description}" /></p>
                            <p class="event-organizer">
                                Visibilité : <c:out value="${g.visibilite == 'prive' ? 'Privé' : 'Public'}" />
                                &middot; Créé par <c:out value="${g.createurNom}" />
                            </p>
                        </div>
                    </div>
                    <form action="${pageContext.request.contextPath}/groupes" method="post">
                        <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                        <input type="hidden" name="action" value="toggle">
                        <input type="hidden" name="groupId" value="${g.idGroupe}">
                        <button type="submit" class="btn-participate ${g.member ? 'is-registered' : ''}">
                            <c:out value="${g.member ? 'Membre ✓' : 'Rejoindre'}" />
                        </button>
                    </form>
                </article>
            </c:forEach>
        </div>

        <c:if test="${empty groupes}">
            <div class="feed-card empty-events-state">
                Aucun groupe disponible pour le moment. Créez le premier !
            </div>
        </c:if>

        <div class="feed-card empty-events-state is-hidden" id="emptyGroupsState">
            Vous n'avez encore rejoint aucun groupe.
        </div>
    </section>

    <!-- Colonne droite : Créer un groupe -->
    <aside class="event-create-column" aria-label="Créer un groupe">
        <div class="feed-card create-event-card">
            <h2 class="create-event-title">Créer un groupe</h2>

            <form action="${pageContext.request.contextPath}/groupes" method="post" class="auth-form">
                <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                <input type="hidden" name="action" value="create">

                <div class="form-group">
                    <label for="groupName">Nom du groupe</label>
                    <input type="text"
                           id="groupName"
                           name="nom"
                           placeholder="Ex. Étudiants Africains à Lyon"
                           required>
                </div>

                <div class="form-group">
                    <label for="groupDescription">Description</label>
                    <textarea id="groupDescription"
                              name="description"
                              rows="3"
                              placeholder="Décrivez le thème et les objectifs du groupe..."></textarea>
                </div>

                <div class="form-group">
                    <label for="groupVisibility">Visibilité</label>
                    <select id="groupVisibility" name="visibilite" class="form-select">
                        <option value="public">Public</option>
                        <option value="prive">Privé</option>
                    </select>
                </div>

                <button type="submit" class="btn btn-primary btn-block">Créer le groupe</button>
            </form>
        </div>
    </aside>
</div>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp" />
