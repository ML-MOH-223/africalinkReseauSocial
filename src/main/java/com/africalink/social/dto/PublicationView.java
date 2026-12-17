package com.africalink.social.dto;

import java.util.List;

/**
 * DTO de présentation d'une publication complète pour les vues JSP.
 */
public class PublicationView {

    private final Integer idPublication;
    private final Integer auteurId;
    private final String auteurNom;
    private final String auteurInitiales;
    private final String auteurPhotoUrl;
    private final String auteurHandle;
    private final String auteurPays;
    private final String contenu;
    private final String visibilite;
    private final String dateRelative;
    private final long reactionsCount;
    private final boolean likedByMe;
    private final List<CommentView> commentaires;
    private final List<MediaView> medias;

    public PublicationView(Integer idPublication, Integer auteurId, String auteurNom,
                           String auteurInitiales, String auteurPhotoUrl, String auteurHandle, String auteurPays,
                           String contenu, String visibilite, String dateRelative,
                           long reactionsCount, boolean likedByMe,
                           List<CommentView> commentaires, List<MediaView> medias) {
        this.idPublication = idPublication;
        this.auteurId = auteurId;
        this.auteurNom = auteurNom;
        this.auteurInitiales = auteurInitiales;
        this.auteurPhotoUrl = auteurPhotoUrl;
        this.auteurHandle = auteurHandle;
        this.auteurPays = auteurPays;
        this.contenu = contenu;
        this.visibilite = visibilite;
        this.dateRelative = dateRelative;
        this.reactionsCount = reactionsCount;
        this.likedByMe = likedByMe;
        this.commentaires = commentaires;
        this.medias = medias;
    }

    public Integer getIdPublication() {
        return idPublication;
    }

    public Integer getAuteurId() {
        return auteurId;
    }

    public String getAuteurNom() {
        return auteurNom;
    }

    public String getAuteurInitiales() {
        return auteurInitiales;
    }

    public String getAuteurPhotoUrl() {
        return auteurPhotoUrl;
    }

    public String getAuteurHandle() {
        return auteurHandle;
    }

    public String getAuteurPays() {
        return auteurPays;
    }

    public String getContenu() {
        return contenu;
    }

    public String getVisibilite() {
        return visibilite;
    }

    public String getDateRelative() {
        return dateRelative;
    }

    public long getReactionsCount() {
        return reactionsCount;
    }

    public boolean isLikedByMe() {
        return likedByMe;
    }

    public List<CommentView> getCommentaires() {
        return commentaires;
    }

    public int getCommentairesCount() {
        return commentaires.size();
    }

    public List<MediaView> getMedias() {
        return medias;
    }
}
