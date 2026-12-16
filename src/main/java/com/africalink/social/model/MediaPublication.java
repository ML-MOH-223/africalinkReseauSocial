package com.africalink.social.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "medias_publications")
public class MediaPublication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_media", nullable = false)
    private Integer idMedia;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_publication", nullable = false)
    private Publication publication;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_fichier", nullable = false)
    private Fichier fichier;

    @Column(name = "ordre_affichage", nullable = false)
    private Short ordreAffichage = 0;

    public Integer getIdMedia() {
        return idMedia;
    }

    public Publication getPublication() {
        return publication;
    }

    public void setPublication(Publication publication) {
        this.publication = publication;
    }

    public Fichier getFichier() {
        return fichier;
    }

    public void setFichier(Fichier fichier) {
        this.fichier = fichier;
    }

    public Short getOrdreAffichage() {
        return ordreAffichage;
    }

    public void setOrdreAffichage(Short ordreAffichage) {
        this.ordreAffichage = ordreAffichage;
    }
}
