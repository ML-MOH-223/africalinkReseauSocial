<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/fragments/header.jsp" />

<div class="app-shell app-shell--events">
    <jsp:include page="/WEB-INF/views/fragments/sidebar.jsp" />

    <!-- Colonne centrale : Liste des événements depuis MySQL -->
    <section class="events-column" aria-label="Liste des événements">
        <c:if test="${not empty sessionScope.eventFlash}">
            <div class="alert alert-success" role="status">
                <c:out value="${sessionScope.eventFlash}" />
            </div>
            <c:remove var="eventFlash" scope="session" />
        </c:if>

        <c:if test="${not empty sessionScope.eventError}">
            <div class="alert alert-error" role="alert">
                <c:out value="${sessionScope.eventError}" />
            </div>
            <c:remove var="eventError" scope="session" />
        </c:if>

        <div class="events-tabs-bar" role="tablist" aria-label="Filtrer les événements">
            <button type="button" class="events-tab is-active" role="tab" aria-selected="true" data-events-filter="upcoming">
                À venir
            </button>
            <button type="button" class="events-tab" role="tab" aria-selected="false" data-events-filter="registered">
                Mes inscriptions
            </button>
            <button type="button" class="events-tab" role="tab" aria-selected="false" data-events-filter="past">
                Passés
            </button>
        </div>

        <div class="events-cards-list" id="eventsCardsList">
            <c:forEach var="ev" items="${evenements}">
                <article class="feed-card event-row-card ${ev.past ? 'is-hidden' : ''}"
                         data-status="${ev.past ? 'past' : 'upcoming'}"
                         data-registered="${ev.registered}"
                         data-searchable="<c:out value='${ev.nom} ${ev.metaLieu} ${ev.organisateurCourt}' />">
                    <div class="event-row-left">
                        <div class="event-date-box ${ev.past ? 'is-past' : ''}">
                            <span class="event-day"><c:out value="${ev.jour}" /></span>
                            <span class="event-month"><c:out value="${ev.mois}" /></span>
                        </div>
                        <div class="event-row-info">
                            <h2><c:out value="${ev.nom}" /></h2>
                            <p class="event-meta"><c:out value="${ev.metaLieu}" /></p>
                            <p class="event-organizer">Organisé par <c:out value="${ev.organisateurCourt}" /></p>
                        </div>
                    </div>

                    <c:choose>
                        <c:when test="${ev.past}">
                            <span class="event-past-badge">Terminé</span>
                        </c:when>
                        <c:otherwise>
                            <form action="${pageContext.request.contextPath}/evenements" method="post">
                                <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                                <input type="hidden" name="action" value="toggle">
                                <input type="hidden" name="eventId" value="${ev.idEvenement}">
                                <button type="submit" class="btn-participate ${ev.registered ? 'is-registered' : ''}">
                                    <c:out value="${ev.registered ? 'Inscrit ✓' : 'Je participe'}" />
                                </button>
                            </form>
                        </c:otherwise>
                    </c:choose>
                </article>
            </c:forEach>
        </div>

        <div class="feed-card empty-events-state is-hidden" id="emptyEventsState">
            Aucun événement dans cette catégorie pour le moment.
        </div>
    </section>

    <!-- Colonne droite : Formulaire Créer un événement -->
    <aside class="event-create-column" aria-label="Créer un événement">
        <div class="feed-card create-event-card">
            <h2 class="create-event-title">Créer un événement</h2>

            <form action="${pageContext.request.contextPath}/evenements" method="post" class="auth-form">
                <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                <input type="hidden" name="action" value="create">

                <div class="form-group">
                    <label for="eventName">Nom</label>
                    <input type="text"
                           id="eventName"
                           name="nom"
                           placeholder="Soirée networking"
                           required>
                </div>

                <div class="form-group">
                    <label for="eventDescription">Description</label>
                    <textarea id="eventDescription"
                              name="description"
                              rows="3"
                              placeholder="Présentez le programme, le public visé..."></textarea>
                </div>

                <div class="form-row">
                    <div class="form-group">
                        <label for="eventLocation">Lieu</label>
                        <input type="text"
                               id="eventLocation"
                               name="lieu"
                               placeholder="Lyon">
                    </div>

                    <div class="form-group">
                        <label for="eventLink">Lien en ligne</label>
                        <input type="url"
                               id="eventLink"
                               name="lienEnLigne"
                               placeholder="https://...">
                    </div>
                </div>

                <div class="form-row">
                    <div class="form-group">
                        <label for="eventStart">Début</label>
                        <input type="text"
                               id="eventStart"
                               name="debut"
                               placeholder="05/12/2026 18:00"
                               required>
                    </div>

                    <div class="form-group">
                        <label for="eventEnd">Fin</label>
                        <input type="text"
                               id="eventEnd"
                               name="fin"
                               placeholder="05/12/2026 22:00">
                    </div>
                </div>

                <button type="submit" class="btn btn-primary btn-block">
                    Publier l'événement
                </button>
            </form>
        </div>
    </aside>
</div>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp" />
