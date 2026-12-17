package com.africalink.social.dto;

/**
 * DTO de présentation d'une suggestion de membre à suivre pour les vues JSP.
 */
public class SuggestionView {

    private final Integer idUtilisateur;
    private final String nomCourt;
    private final String initiales;
    private final boolean followed;

    public SuggestionView(Integer idUtilisateur, String nomCourt, String initiales, boolean followed) {
        this.idUtilisateur = idUtilisateur;
        this.nomCourt = nomCourt;
        this.initiales = initiales;
        this.followed = followed;
    }

    public Integer getIdUtilisateur() {
        return idUtilisateur;
    }

    public String getNomCourt() {
        return nomCourt;
    }

    public String getInitiales() {
        return initiales;
    }

    public boolean isFollowed() {
        return followed;
    }
}
