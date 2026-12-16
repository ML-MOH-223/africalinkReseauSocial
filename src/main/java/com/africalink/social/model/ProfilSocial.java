package com.africalink.social.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "profils_sociaux")
public class ProfilSocial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_profil_social", nullable = false)
    private Integer idProfilSocial;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_utilisateur", nullable = false, unique = true)
    private Utilisateur utilisateur;

    @Column(name = "pseudo", nullable = false, unique = true, length = 80)
    private String pseudo;

    @Column(name = "biographie", length = 1000)
    private String biographie;

    @Column(name = "photo_profil", length = 1000)
    private String photoProfil;

    @Column(name = "pays_affiche", length = 100)
    private String paysAffiche;

    @Column(name = "date_creation", nullable = false, insertable = false, updatable = false)
    private LocalDateTime dateCreation;

    public Integer getIdProfilSocial() {
        return idProfilSocial;
    }

    public void setIdProfilSocial(Integer idProfilSocial) {
        this.idProfilSocial = idProfilSocial;
    }

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }

    public String getPseudo() {
        return pseudo;
    }

    public void setPseudo(String pseudo) {
        this.pseudo = pseudo;
    }

    public String getBiographie() {
        return biographie;
    }

    public void setBiographie(String biographie) {
        this.biographie = biographie;
    }

    public String getPhotoProfil() {
        return photoProfil;
    }

    public void setPhotoProfil(String photoProfil) {
        this.photoProfil = photoProfil;
    }

    public String getPaysAffiche() {
        return paysAffiche;
    }

    public void setPaysAffiche(String paysAffiche) {
        this.paysAffiche = paysAffiche;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }
}
