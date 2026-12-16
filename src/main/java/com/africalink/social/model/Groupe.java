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

import java.time.LocalDateTime;

@Entity
@Table(name = "groupes")
public class Groupe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_groupe", nullable = false)
    private Integer idGroupe;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_createur", nullable = false)
    private Utilisateur createur;

    @Column(name = "nom", nullable = false, length = 180)
    private String nom;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "visibilite", nullable = false, columnDefinition = "enum('public','prive')")
    private String visibilite = "public";

    @Column(name = "date_creation", nullable = false, insertable = false, updatable = false)
    private LocalDateTime dateCreation;

    public Integer getIdGroupe() {
        return idGroupe;
    }

    public Utilisateur getCreateur() {
        return createur;
    }

    public void setCreateur(Utilisateur createur) {
        this.createur = createur;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getVisibilite() {
        return visibilite;
    }

    public void setVisibilite(String visibilite) {
        this.visibilite = visibilite;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }
}
