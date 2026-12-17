package com.africalink.social.dto;

/**
 * DTO de présentation d'un événement pour les vues JSP.
 */
public class EvenementView {

    private final Integer idEvenement;
    private final String nom;
    private final String description;
    private final String metaLieu;
    private final String organisateurCourt;
    private final String jour;
    private final String mois;
    private final String heure;
    private final boolean registered;
    private final boolean past;

    public EvenementView(Integer idEvenement, String nom, String description, String metaLieu,
                         String organisateurCourt, String jour, String mois, String heure,
                         boolean registered, boolean past) {
        this.idEvenement = idEvenement;
        this.nom = nom;
        this.description = description;
        this.metaLieu = metaLieu;
        this.organisateurCourt = organisateurCourt;
        this.jour = jour;
        this.mois = mois;
        this.heure = heure;
        this.registered = registered;
        this.past = past;
    }

    public Integer getIdEvenement() {
        return idEvenement;
    }

    public String getNom() {
        return nom;
    }

    public String getDescription() {
        return description;
    }

    public String getMetaLieu() {
        return metaLieu;
    }

    public String getOrganisateurCourt() {
        return organisateurCourt;
    }

    public String getJour() {
        return jour;
    }

    public String getMois() {
        return mois;
    }

    public String getHeure() {
        return heure;
    }

    public boolean isRegistered() {
        return registered;
    }

    public boolean isPast() {
        return past;
    }
}
