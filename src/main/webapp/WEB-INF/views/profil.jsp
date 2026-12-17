<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/fragments/header.jsp" />

<div class="app-shell app-shell--profile">
    <jsp:include page="/WEB-INF/views/fragments/sidebar.jsp" />

    <section class="profile-column" aria-label="Profil social">
        <c:if test="${not empty sessionScope.profileFlash}">
            <div class="alert alert-success" role="status">
                <c:out value="${sessionScope.profileFlash}" />
            </div>
            <c:remove var="profileFlash" scope="session" />
        </c:if>

        <c:if test="${not empty sessionScope.profileError}">
            <div class="alert alert-error" role="alert">
                <c:out value="${sessionScope.profileError}" />
            </div>
            <c:remove var="profileError" scope="session" />
        </c:if>

        <!-- Carte principale du profil connecté à MySQL -->
        <div class="feed-card profile-hero-card">
            <div class="profile-cover" aria-hidden="true"></div>

            <div class="profile-body">
                <div class="profile-avatar-row">
                    <div class="profile-avatar-wrap">
                        <span class="profile-avatar">
                            <c:choose>
                                <c:when test="${not empty profilSocial.photoProfil}">
                                    <img src="${pageContext.request.contextPath}${profilSocial.photoProfil}"
                                         alt="Photo de profil"
                                         class="avatar-img">
                                </c:when>
                                <c:otherwise>
                                    <c:out value="${sessionScope.utilisateur.initiales}" />
                                </c:otherwise>
                            </c:choose>
                        </span>
                        <form id="avatarUploadForm"
                              action="${pageContext.request.contextPath}/profil?csrfToken=${sessionScope.csrfToken}"
                              method="post"
                              enctype="multipart/form-data">
                            <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                            <input type="hidden" name="action" value="uploadPhoto">
                            <input type="file"
                                   id="avatarFileInput"
                                   name="photoFile"
                                   accept="image/jpeg,image/png,image/webp,image/gif"
                                   class="sr-only">
                            <button type="button"
                                    class="avatar-upload-btn"
                                    id="triggerAvatarUpload"
                                    title="Changer la photo de profil"
                                    aria-label="Changer la photo de profil">
                                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                    <path d="M23 19a2 2 0 0 1-2 2H3a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h4l2-3h6l2 3h4a2 2 0 0 1 2 2z"/>
                                    <circle cx="12" cy="13" r="4"/>
                                </svg>
                            </button>
                        </form>
                    </div>

                    <div class="profile-actions">
                        <button type="button" class="btn-edit-profile" id="openEditProfileBtn">
                            Modifier le profil
                        </button>
                    </div>
                </div>

                <div class="profile-identity">
                    <h1 class="profile-name">
                        <c:out value="${sessionScope.utilisateur.nomComplet}" />
                    </h1>
                    <span class="profile-handle">
                        <c:out value="${sessionScope.userHandle}" />
                    </span>
                </div>

                <p class="profile-bio">
                    <c:out value="${not empty profilSocial.biographie ? profilSocial.biographie : 'Membre de la communauté AfricaLink-Social.'}" />
                </p>

                <p class="profile-location">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                        <path d="M12 21s-6-5.4-6-10a6 6 0 1 1 12 0c0 4.6-6 10-6 10z"/>
                        <circle cx="12" cy="11" r="2.2"/>
                    </svg>
                    <span><c:out value="${not empty profilSocial.paysAffiche ? profilSocial.paysAffiche : sessionScope.utilisateur.pays}" /></span>
                </p>

                <!-- Compteurs réels depuis MySQL -->
                <div class="profile-stats">
                    <div class="stat-item">
                        <strong><c:out value="${publicationsCount}" /></strong>
                        <span>Publications</span>
                    </div>
                    <div class="stat-item">
                        <strong><c:out value="${followersCount}" /></strong>
                        <span>Abonnés</span>
                    </div>
                    <div class="stat-item">
                        <strong><c:out value="${followingCount}" /></strong>
                        <span>Abonnements</span>
                    </div>
                </div>
            </div>
        </div>

        <!-- Formulaire d'édition du profil -->
        <div class="feed-card profile-edit-card is-hidden" id="editProfileCard">
            <div class="edit-card-head">
                <h2>Modifier le profil</h2>
                <button type="button" class="close-edit-btn" id="closeEditProfileBtn" aria-label="Fermer">&times;</button>
            </div>
            <form action="${pageContext.request.contextPath}/profil?csrfToken=${sessionScope.csrfToken}" method="post" enctype="multipart/form-data" class="auth-form">
                <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                <div class="form-group">
                    <label for="editPhotoFile">Photo de profil (JPG, PNG, WEBP — 5 Mo max)</label>
                    <input type="file"
                           id="editPhotoFile"
                           name="photoFile"
                           accept="image/jpeg,image/png,image/webp,image/gif">
                </div>
                <div class="form-row">
                    <div class="form-group">
                        <label for="editPrenom">Prénom</label>
                        <input type="text"
                               id="editPrenom"
                               name="prenom"
                               value="<c:out value='${sessionScope.utilisateur.prenom}' />"
                               required>
                    </div>
                    <div class="form-group">
                        <label for="editNom">Nom</label>
                        <input type="text"
                               id="editNom"
                               name="nom"
                               value="<c:out value='${sessionScope.utilisateur.nom}' />"
                               required>
                    </div>
                </div>

                <div class="form-row">
                    <div class="form-group">
                        <label for="editHandle">Pseudo</label>
                        <input type="text"
                               id="editHandle"
                               name="handle"
                               value="<c:out value='${profilSocial.pseudo}' />"
                               required>
                    </div>
                    <div class="form-group">
                        <label for="editCountry">Pays affiché</label>
                        <input type="text"
                               id="editCountry"
                               name="country"
                               value="<c:out value='${not empty profilSocial.paysAffiche ? profilSocial.paysAffiche : sessionScope.utilisateur.pays}' />"
                               required>
                    </div>
                </div>

                <div class="form-group">
                    <label for="editBio">Biographie</label>
                    <textarea id="editBio" name="bio" rows="2"><c:out value="${profilSocial.biographie}" /></textarea>
                </div>

                <div class="edit-actions">
                    <button type="button" class="btn-cancel-edit" id="cancelEditProfileBtn">Annuler</button>
                    <button type="submit" class="btn-publish">Enregistrer</button>
                </div>
            </form>
        </div>

        <!-- Onglets Publications / Groupes / Événements -->
        <div class="feed-card profile-tabs-card">
            <div class="profile-tabs" role="tablist" aria-label="Contenu du profil">
                <button type="button" class="profile-tab is-active" role="tab" aria-selected="true" data-tab="publications">
                    Publications
                </button>
                <button type="button" class="profile-tab" role="tab" aria-selected="false" data-tab="groupes">
                    Groupes
                </button>
                <button type="button" class="profile-tab" role="tab" aria-selected="false" data-tab="evenements">
                    Événements
                </button>
            </div>

            <!-- Onglet Publications -->
            <div class="tab-panel" id="tab-publications">
                <div class="posts-list" id="postsList">
                    <c:forEach var="pub" items="${userPublications}">
                        <article class="profile-post-item post-card">
                            <div class="post-header">
                                <div class="post-author">
                                    <span class="avatar-circle avatar-muted"><c:out value="${pub.auteurInitiales}" /></span>
                                    <div class="post-author-meta">
                                        <div class="author-line">
                                            <strong><c:out value="${pub.auteurNom}" /></strong>
                                            <span class="author-handle"><c:out value="${pub.auteurHandle}" /></span>
                                        </div>
                                        <span class="post-time">
                                            <c:out value="${pub.auteurPays}" /> &middot; <c:out value="${pub.dateRelative}" />
                                        </span>
                                    </div>
                                </div>
                                <div class="post-owner-actions">
                                    <button type="button" class="icon-action-btn edit-post-toggle-btn" title="Modifier la publication" aria-label="Modifier la publication">
                                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                            <path d="M12 20h9"/>
                                            <path d="M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4 12.5-12.5z"/>
                                        </svg>
                                    </button>
                                    <form action="${pageContext.request.contextPath}/fil"
                                          method="post"
                                          onsubmit="return confirm('Voulez-vous vraiment supprimer cette publication ?');">
                                        <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                                        <input type="hidden" name="action" value="delete">
                                        <input type="hidden" name="publicationId" value="${pub.idPublication}">
                                        <input type="hidden" name="returnTo" value="/profil">
                                        <button type="submit" class="icon-action-btn icon-action-btn--danger" title="Supprimer la publication" aria-label="Supprimer la publication">
                                            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                                <path d="M3 6h18"/>
                                                <path d="M8 6V4h8v2"/>
                                                <path d="M19 6l-1 14H6L5 6"/>
                                                <path d="M10 11v6M14 11v6"/>
                                            </svg>
                                        </button>
                                    </form>
                                </div>
                            </div>

                            <p class="post-text"><c:out value="${pub.contenu}" /></p>

                            <form action="${pageContext.request.contextPath}/fil" method="post" class="post-edit-form is-hidden">
                                <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                                <input type="hidden" name="action" value="update">
                                <input type="hidden" name="publicationId" value="${pub.idPublication}">
                                <input type="hidden" name="returnTo" value="/profil">
                                <textarea name="contenu" rows="2" required><c:out value="${pub.contenu}" /></textarea>
                                <div class="post-edit-bar">
                                    <select name="visibilite" class="post-edit-select">
                                        <option value="public" ${pub.visibilite == 'public' ? 'selected' : ''}>Publique</option>
                                        <option value="abonnes" ${pub.visibilite == 'abonnes' ? 'selected' : ''}>Abonnés</option>
                                        <option value="prive" ${pub.visibilite == 'prive' ? 'selected' : ''}>Privée</option>
                                    </select>
                                    <div class="post-edit-btns">
                                        <button type="button" class="btn-cancel-sm cancel-edit-post-btn">Annuler</button>
                                        <button type="submit" class="btn-save-sm">Enregistrer</button>
                                    </div>
                                </div>
                            </form>

                            <c:forEach var="m" items="${pub.medias}">
                                <c:choose>
                                    <c:when test="${m.image}">
                                        <img src="${pageContext.request.contextPath}${m.url}"
                                             alt="<c:out value='${m.nomFichier}' />"
                                             class="post-media-img">
                                    </c:when>
                                    <c:when test="${m.video}">
                                        <video src="${pageContext.request.contextPath}${m.url}"
                                               controls
                                               class="post-media-video"></video>
                                    </c:when>
                                    <c:otherwise>
                                        <a href="${pageContext.request.contextPath}${m.url}"
                                           target="_blank"
                                           rel="noopener"
                                           class="post-file-chip">
                                            &#128206; <c:out value="${m.nomFichier}" />
                                        </a>
                                    </c:otherwise>
                                </c:choose>
                            </c:forEach>

                            <div class="post-actions">
                                <form action="${pageContext.request.contextPath}/fil" method="post">
                                    <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                                    <input type="hidden" name="action" value="react">
                                    <input type="hidden" name="publicationId" value="${pub.idPublication}">
                                    <input type="hidden" name="returnTo" value="/profil">
                                    <button type="submit" class="post-action-btn ${pub.likedByMe ? 'is-liked' : ''}">
                                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                            <path d="M12 20.5s-7.5-4.7-9.2-9.2C1.7 8.3 3.7 5 7 5c2 0 3.6 1 5 2.7C13.4 6 15 5 17 5c3.3 0 5.3 3.3 4.2 6.3-1.7 4.5-9.2 9.2-9.2 9.2z"/>
                                        </svg>
                                        <span>Réagir &middot; <em class="action-count"><c:out value="${pub.reactionsCount}" /></em></span>
                                    </button>
                                </form>
                                <button type="button" class="post-action-btn comment-toggle-btn">
                                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                        <path d="M21 14a2 2 0 0 1-2 2H8l-4 4V6a2 2 0 0 1 2-2h13a2 2 0 0 1 2 2z"/>
                                    </svg>
                                    <span>Commenter &middot; <em class="action-count"><c:out value="${pub.commentairesCount}" /></em></span>
                                </button>
                            </div>

                            <form action="${pageContext.request.contextPath}/fil" method="post" class="comment-form is-hidden">
                                <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                                <input type="hidden" name="action" value="comment">
                                <input type="hidden" name="publicationId" value="${pub.idPublication}">
                                <input type="hidden" name="returnTo" value="/profil">
                                <input type="text" name="contenu" placeholder="Écrire un commentaire..." required>
                                <button type="submit">Envoyer</button>
                            </form>
                        </article>
                    </c:forEach>
                    <c:if test="${empty userPublications}">
                        <p class="event-meta">Vous n'avez encore publié aucun message.</p>
                    </c:if>
                </div>
            </div>

            <!-- Onglet Groupes -->
            <div class="tab-panel is-hidden" id="tab-groupes">
                <c:if test="${not empty userGroups}">
                    <div class="profile-mini-grid">
                        <c:forEach var="g" items="${userGroups}">
                            <div class="mini-item-card">
                                <strong><c:out value="${g.nom}" /></strong>
                                <span><c:out value="${g.membresCount}" /> membre(s) &middot; <c:out value="${g.visibilite}" /></span>
                            </div>
                        </c:forEach>
                    </div>
                </c:if>
                <c:if test="${empty userGroups}">
                    <p class="event-meta">Vous n'êtes membre d'aucun groupe pour le moment.</p>
                </c:if>
            </div>

            <!-- Onglet Événements -->
            <div class="tab-panel is-hidden" id="tab-evenements">
                <c:if test="${not empty userEvents}">
                    <ul class="events-list">
                        <c:forEach var="ev" items="${userEvents}">
                            <li class="event-item">
                                <div class="event-date-badge">
                                    <span class="event-day"><c:out value="${ev.jour}" /></span>
                                    <span class="event-month"><c:out value="${ev.mois}" /></span>
                                </div>
                                <div class="event-info">
                                    <strong><c:out value="${ev.nom}" /></strong>
                                    <span><c:out value="${ev.metaLieu}" /></span>
                                </div>
                            </li>
                        </c:forEach>
                    </ul>
                </c:if>
                <c:if test="${empty userEvents}">
                    <p class="event-meta">Aucune inscription à un événement pour le moment.</p>
                </c:if>
            </div>
        </div>
    </section>
</div>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp" />
