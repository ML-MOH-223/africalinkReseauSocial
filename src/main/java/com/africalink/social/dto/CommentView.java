package com.africalink.social.dto;

/**
 * DTO de présentation d'un commentaire pour les vues JSP.
 */
public class CommentView {

    private final String auteurNom;
    private final String auteurInitiales;
    private final String contenu;

    public CommentView(String auteurNom, String auteurInitiales, String contenu) {
        this.auteurNom = auteurNom;
        this.auteurInitiales = auteurInitiales;
        this.contenu = contenu;
    }

    public String getAuteurNom() {
        return auteurNom;
    }

    public String getAuteurInitiales() {
        return auteurInitiales;
    }

    public String getContenu() {
        return contenu;
    }
}
