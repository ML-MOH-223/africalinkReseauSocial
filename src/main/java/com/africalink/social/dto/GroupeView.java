package com.africalink.social.dto;

/**
 * DTO de présentation d'un groupe pour les vues JSP.
 */
public class GroupeView {

    private final Integer idGroupe;
    private final String nom;
    private final String description;
    private final String visibilite;
    private final String createurNom;
    private final long membresCount;
    private final boolean member;

    public GroupeView(Integer idGroupe, String nom, String description, String visibilite,
                      String createurNom, long membresCount, boolean member) {
        this.idGroupe = idGroupe;
        this.nom = nom;
        this.description = description;
        this.visibilite = visibilite;
        this.createurNom = createurNom;
        this.membresCount = membresCount;
        this.member = member;
    }

    public Integer getIdGroupe() {
        return idGroupe;
    }

    public String getNom() {
        return nom;
    }

    public String getDescription() {
        return description;
    }

    public String getVisibilite() {
        return visibilite;
    }

    public String getCreateurNom() {
        return createurNom;
    }

    public long getMembresCount() {
        return membresCount;
    }

    public boolean isMember() {
        return member;
    }
}
