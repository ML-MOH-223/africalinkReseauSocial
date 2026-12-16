package com.africalink.social.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "membres_groupes")
public class MembreGroupe {

    @EmbeddedId
    private MembreGroupeId id;

    @Column(name = "role", nullable = false, columnDefinition = "enum('membre','moderateur','administrateur')")
    private String role = "membre";

    @Column(name = "date_adhesion", nullable = false, insertable = false, updatable = false)
    private LocalDateTime dateAdhesion;

    public MembreGroupe() {
    }

    public MembreGroupe(Integer idGroupe, Integer idUtilisateur, String role) {
        this.id = new MembreGroupeId(idGroupe, idUtilisateur);
        this.role = role;
    }

    public MembreGroupeId getId() {
        return id;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public LocalDateTime getDateAdhesion() {
        return dateAdhesion;
    }
}
