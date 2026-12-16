package com.africalink.social.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "abonnements")
public class Abonnement {

    @EmbeddedId
    private AbonnementId id;

    @Column(name = "date_creation", nullable = false, insertable = false, updatable = false)
    private LocalDateTime dateCreation;

    public Abonnement() {
    }

    public Abonnement(Integer idAbonne, Integer idAbonnement) {
        this.id = new AbonnementId(idAbonne, idAbonnement);
    }

    public AbonnementId getId() {
        return id;
    }

    public void setId(AbonnementId id) {
        this.id = id;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }
}
