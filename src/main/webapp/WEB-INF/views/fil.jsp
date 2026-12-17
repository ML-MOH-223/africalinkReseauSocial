<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/fragments/header.jsp" />

<div class="app-shell app-shell--modern-feed">
    <jsp:include page="/WEB-INF/views/fragments/sidebar.jsp" />

    <!-- Espace principal inspiré du modèle moderne (charte bleu nuit & orange) -->
    <section class="modern-feed-main" aria-label="Fil d'actualité">
        <c:if test="${not empty sessionScope.feedFlash}">
            <div class="alert alert-success" role="status">
                <c:out value="${sessionScope.feedFlash}" />
            </div>
            <c:remove var="feedFlash" scope="session" />
        </c:if>

        <c:if test="${not empty sessionScope.feedError}">
            <div class="alert alert-error" role="alert">
                <c:out value="${sessionScope.feedError}" />
            </div>
            <c:remove var="feedError" scope="session" />
        </c:if>

        <!-- Bandeau horizontal façon Stories : bouton "+" Publier + Membres à suivre -->
        <div class="stories-strip-section">
            <div class="section-heading-row">
                <h2 class="section-heading">Communauté &amp; À suivre</h2>
                <button type="button" class="btn-create-pill" id="focusComposerBtn">
                    + Créer une publication
                </button>
            </div>

            <div class="stories-strip">
                <!-- Bouton circulaire + pour créer une publication -->
                <button type="button" class="story-item story-add-trigger" id="storyAddBtn" title="Nouvelle publication">
                    <span class="story-ring story-ring--add">+</span>
                    <span class="story-label">Publier</span>
                </button>

                <!-- Membres suggérés depuis MySQL -->
                <c:forEach var="s" items="${suggestions}">
                    <div class="story-item">
                        <span class="story-ring ${s.followed ? 'is-followed' : ''}">
                            <span class="story-avatar-inner"><c:out value="${s.initiales}" /></span>
                        </span>
                        <span class="story-label"><c:out value="${s.nomCourt}" /></span>
                        <form action="${pageContext.request.contextPath}/fil" method="post">
                            <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                            <input type="hidden" name="action" value="follow">
                            <input type="hidden" name="targetUserId" value="${s.idUtilisateur}">
                            <button type="submit" class="story-follow-chip ${s.followed ? 'is-following' : ''}">
                                <c:out value="${s.followed ? 'Suivi ✓' : 'Suivre'}" />
                            </button>
                        </form>
                    </div>
                </c:forEach>
            </div>
        </div>

        <!-- Boîte de publication moderne (Photo / Vidéo / Fichier + Emoji + Visibilité) -->
        <div class="modern-composer-card" id="composerCard">
            <form action="${pageContext.request.contextPath}/fil?csrfToken=${sessionScope.csrfToken}"
                  method="post"
                  enctype="multipart/form-data"
                  class="composer-form">
                <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                <input type="hidden" name="action" value="publish">
                <div class="composer-top">
                    <span class="avatar-circle avatar-user">
                        <c:choose>
                            <c:when test="${not empty sessionScope.userPhotoUrl}">
                                <img src="${pageContext.request.contextPath}${sessionScope.userPhotoUrl}"
                                     alt="Photo de profil"
                                     class="avatar-img">
                            </c:when>
                            <c:otherwise>
                                <c:out value="${not empty sessionScope.userInitials ? sessionScope.userInitials : 'AL'}" />
                            </c:otherwise>
                        </c:choose>
                    </span>
                    <input type="text"
                           id="postContentInput"
                           name="contenu"
                           class="composer-input"
                           placeholder="Partagez une expérience, un conseil, une actualité..."
                           aria-label="Partagez une expérience, un conseil, une actualité">
                </div>

                <div class="composer-media-preview is-hidden" id="composerMediaPreview">
                    <img id="composerPreviewImg" src="" alt="Aperçu" class="is-hidden">
                    <div class="composer-file-chip is-hidden" id="composerFileChip"></div>
                    <button type="button" class="remove-media-btn" id="removeMediaBtn" aria-label="Retirer le fichier">&times;</button>
                </div>

                <div class="composer-actions">
                    <div class="composer-tools">
                        <input type="file"
                               id="postMediaInput"
                               name="mediaFile"
                               accept="image/*,video/*,.pdf,.doc,.docx,.txt"
                               class="sr-only">
                        <button type="button" class="tool-pill" id="addMediaBtn">
                            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                <rect x="3" y="4" width="18" height="16" rx="2"/>
                                <circle cx="8.5" cy="9.5" r="1.5"/>
                                <path d="M21 16l-5-5L5 20"/>
                            </svg>
                            <span>Photo / Vidéo / Fichier</span>
                        </button>

                        <div class="emoji-picker-wrap">
                            <button type="button" class="tool-pill" id="emojiToggleBtn" aria-expanded="false" aria-controls="emojiPicker">
                                <span aria-hidden="true">&#128522;</span>
                                <span>Emoji</span>
                            </button>
                            <div class="emoji-picker is-hidden" id="emojiPicker" role="menu" aria-label="Choisir un emoji">
                                <button type="button" class="emoji-btn">🌍</button>
                                <button type="button" class="emoji-btn">🇨🇮</button>
                                <button type="button" class="emoji-btn">🇸🇳</button>
                                <button type="button" class="emoji-btn">🇲🇱</button>
                                <button type="button" class="emoji-btn">🇨🇲</button>
                                <button type="button" class="emoji-btn">🇲🇦</button>
                                <button type="button" class="emoji-btn">🇩🇿</button>
                                <button type="button" class="emoji-btn">🇹🇳</button>
                                <button type="button" class="emoji-btn">😊</button>
                                <button type="button" class="emoji-btn">😂</button>
                                <button type="button" class="emoji-btn">🤩</button>
                                <button type="button" class="emoji-btn">❤️</button>
                                <button type="button" class="emoji-btn">🔥</button>
                                <button type="button" class="emoji-btn">👏</button>
                                <button type="button" class="emoji-btn">🙌</button>
                                <button type="button" class="emoji-btn">🙏</button>
                                <button type="button" class="emoji-btn">🎉</button>
                                <button type="button" class="emoji-btn">💡</button>
                                <button type="button" class="emoji-btn">🎓</button>
                                <button type="button" class="emoji-btn">✈️</button>
                                <button type="button" class="emoji-btn">💼</button>
                                <button type="button" class="emoji-btn">🤝</button>
                                <button type="button" class="emoji-btn">🎵</button>
                                <button type="button" class="emoji-btn">👍</button>
                            </div>
                        </div>

                        <label class="tool-pill visibility-pill">
                            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                <circle cx="12" cy="12" r="9"/>
                                <path d="M3.6 9h16.8M3.6 15h16.8M12 3a13 13 0 0 0 0 18M12 3a13 13 0 0 1 0 18"/>
                            </svg>
                            <span>Visibilité :</span>
                            <select name="visibilite" aria-label="Visibilité de la publication">
                                <option value="public">Publique</option>
                                <option value="abonnes">Abonnés</option>
                                <option value="prive">Privée</option>
                            </select>
                        </label>
                    </div>

                    <button type="submit" class="btn-publish btn-publish--pill">Publier</button>
                </div>
            </form>
        </div>

        <!-- En-tête de section Publications récentes -->
        <div class="section-heading-row">
            <h2 class="section-heading">Publications récentes</h2>
            <c:if test="${not empty upcomingEvents}">
                <a href="${pageContext.request.contextPath}/evenements" class="section-link">
                    Prochains événements &rarr;
                </a>
            </c:if>
        </div>

        <!-- Grille moderne de cartes de publications -->
        <div class="modern-posts-grid" id="postsList">
            <c:forEach var="pub" items="${publications}">
                <article class="modern-post-card post-card"
                         data-searchable="<c:out value='${pub.auteurNom} ${pub.auteurHandle} ${pub.auteurPays} ${pub.contenu}' />">

                    <!-- Médias en tête de carte façon galerie moderne -->
                    <c:forEach var="m" items="${pub.medias}">
                        <c:choose>
                            <c:when test="${m.image}">
                                <div class="modern-card-media">
                                    <img src="${pageContext.request.contextPath}${m.url}"
                                         alt="<c:out value='${m.nomFichier}' />"
                                         class="modern-card-img"
                                         loading="lazy"
                                         decoding="async">
                                    <c:if test="${pub.reactionsCount >= 1}">
                                        <span class="card-hot-badge">Populaire</span>
                                    </c:if>
                                </div>
                            </c:when>
                            <c:when test="${m.video}">
                                <div class="modern-card-media">
                                    <video src="${pageContext.request.contextPath}${m.url}"
                                           controls
                                           class="modern-card-video"></video>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="modern-card-file-bar">
                                    <a href="${pageContext.request.contextPath}${m.url}"
                                       target="_blank"
                                       rel="noopener"
                                       class="post-file-chip">
                                        &#128206; <c:out value="${m.nomFichier}" />
                                    </a>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </c:forEach>

                    <div class="modern-card-body">
                        <div class="post-header">
                            <div class="post-author">
                                <span class="avatar-circle avatar-sm avatar-muted">
                                    <c:choose>
                                        <c:when test="${not empty pub.auteurPhotoUrl}">
                                            <img src="${pageContext.request.contextPath}${pub.auteurPhotoUrl}"
                                                 alt="<c:out value='${pub.auteurNom}' />"
                                                 class="avatar-img">
                                        </c:when>
                                        <c:otherwise>
                                            <c:out value="${pub.auteurInitiales}" />
                                        </c:otherwise>
                                    </c:choose>
                                </span>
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
                                <c:choose>
                                    <c:when test="${pub.auteurId == sessionScope.utilisateur.idUtilisateur}">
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
                                            <button type="submit" class="icon-action-btn icon-action-btn--danger" title="Supprimer la publication" aria-label="Supprimer la publication">
                                                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                                    <path d="M3 6h18"/>
                                                    <path d="M8 6V4h8v2"/>
                                                    <path d="M19 6l-1 14H6L5 6"/>
                                                    <path d="M10 11v6M14 11v6"/>
                                                </svg>
                                            </button>
                                        </form>
                                    </c:when>
                                    <c:otherwise>
                                        <form action="${pageContext.request.contextPath}/fil" method="post">
                                            <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                                            <input type="hidden" name="action" value="report">
                                            <input type="hidden" name="publicationId" value="${pub.idPublication}">
                                            <button type="submit" class="report-btn" title="Signaler cette publication">
                                                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                                    <path d="M4 21V4"/>
                                                    <path d="M4 4h12l-2 4 2 4H4"/>
                                                </svg>
                                            </button>
                                        </form>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>

                        <p class="post-text modern-post-text"><c:out value="${pub.contenu}" /></p>

                        <c:if test="${pub.auteurId == sessionScope.utilisateur.idUtilisateur}">
                            <form action="${pageContext.request.contextPath}/fil" method="post" class="post-edit-form is-hidden">
                                <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                                <input type="hidden" name="action" value="update">
                                <input type="hidden" name="publicationId" value="${pub.idPublication}">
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
                        </c:if>

                        <div class="modern-card-footer">
                            <div class="post-actions">
                                <form action="${pageContext.request.contextPath}/fil" method="post">
                                    <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                                    <input type="hidden" name="action" value="react">
                                    <input type="hidden" name="publicationId" value="${pub.idPublication}">
                                    <button type="submit" class="post-action-btn ${pub.likedByMe ? 'is-liked' : ''}">
                                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                            <path d="M12 20.5s-7.5-4.7-9.2-9.2C1.7 8.3 3.7 5 7 5c2 0 3.6 1 5 2.7C13.4 6 15 5 17 5c3.3 0 5.3 3.3 4.2 6.3-1.7 4.5-9.2 9.2-9.2 9.2z"/>
                                        </svg>
                                        <span><em class="action-count"><c:out value="${pub.reactionsCount}" /></em></span>
                                    </button>
                                </form>

                                <button type="button" class="post-action-btn comment-toggle-btn">
                                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                        <path d="M21 14a2 2 0 0 1-2 2H8l-4 4V6a2 2 0 0 1 2-2h13a2 2 0 0 1 2 2z"/>
                                    </svg>
                                    <span><em class="action-count"><c:out value="${pub.commentairesCount}" /></em></span>
                                </button>
                            </div>
                            <span class="visibility-tag">
                                <c:out value="${pub.visibilite == 'prive' ? 'Privé' : (pub.visibilite == 'abonnes' ? 'Abonnés' : 'Public')}" />
                            </span>
                        </div>

                        <c:if test="${not empty pub.commentaires}">
                            <div class="post-comments">
                                <c:forEach var="com" items="${pub.commentaires}">
                                    <div class="comment-item">
                                        <span class="avatar-circle avatar-sm avatar-muted">
                                            <c:out value="${com.auteurInitiales}" />
                                        </span>
                                        <p>
                                            <strong><c:out value="${com.auteurNom}" /></strong>
                                            <c:out value="${com.contenu}" />
                                        </p>
                                    </div>
                                </c:forEach>
                            </div>
                        </c:if>

                        <form action="${pageContext.request.contextPath}/fil" method="post" class="comment-form is-hidden">
                            <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                            <input type="hidden" name="action" value="comment">
                            <input type="hidden" name="publicationId" value="${pub.idPublication}">
                            <input type="text" name="contenu" placeholder="Écrire un commentaire..." aria-label="Écrire un commentaire" required>
                            <button type="submit">Envoyer</button>
                        </form>
                    </div>
                </article>
            </c:forEach>
        </div>

        <c:if test="${empty publications}">
            <div class="feed-card empty-events-state">
                Aucune publication pour le moment. Partagez votre première actualité !
            </div>
        </c:if>

        <!-- Bandeau compact des prochains événements -->
        <c:if test="${not empty upcomingEvents}">
            <div class="events-strip-section">
                <div class="section-heading-row">
                    <h2 class="section-heading">Prochains événements</h2>
                    <a href="${pageContext.request.contextPath}/evenements" class="section-link">Tout voir &rarr;</a>
                </div>
                <div class="modern-events-strip">
                    <c:forEach var="ev" items="${upcomingEvents}">
                        <a href="${pageContext.request.contextPath}/evenements" class="modern-event-pill">
                            <div class="event-date-badge">
                                <span class="event-day"><c:out value="${ev.jour}" /></span>
                                <span class="event-month"><c:out value="${ev.mois}" /></span>
                            </div>
                            <div class="event-info">
                                <strong><c:out value="${ev.nom}" /></strong>
                                <span><c:out value="${ev.metaLieu}" /></span>
                            </div>
                        </a>
                    </c:forEach>
                </div>
            </div>
        </c:if>
    </section>
</div>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp" />
