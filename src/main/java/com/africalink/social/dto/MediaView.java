package com.africalink.social.dto;

/**
 * DTO de présentation d'une pièce jointe de publication pour les vues JSP.
 */
public class MediaView {

    private final String url;
    private final String nomFichier;
    private final String typeMime;

    public MediaView(String url, String nomFichier, String typeMime) {
        this.url = url;
        this.nomFichier = nomFichier;
        this.typeMime = typeMime == null ? "" : typeMime.toLowerCase();
    }

    public String getUrl() {
        return url;
    }

    public String getNomFichier() {
        return nomFichier;
    }

    public String getTypeMime() {
        return typeMime;
    }

    public boolean isImage() {
        return typeMime.startsWith("image/");
    }

    public boolean isVideo() {
        return typeMime.startsWith("video/");
    }
}
