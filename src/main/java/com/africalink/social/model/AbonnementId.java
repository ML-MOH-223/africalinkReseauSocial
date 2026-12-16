package com.africalink.social.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class AbonnementId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "id_abonne", nullable = false)
    private Integer idAbonne;

    @Column(name = "id_abonnement", nullable = false)
    private Integer idAbonnement;

    public AbonnementId() {
    }

    public AbonnementId(Integer idAbonne, Integer idAbonnement) {
        this.idAbonne = idAbonne;
        this.idAbonnement = idAbonnement;
    }

    public Integer getIdAbonne() {
        return idAbonne;
    }

    public void setIdAbonne(Integer idAbonne) {
        this.idAbonne = idAbonne;
    }

    public Integer getIdAbonnement() {
        return idAbonnement;
    }

    public void setIdAbonnement(Integer idAbonnement) {
        this.idAbonnement = idAbonnement;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AbonnementId that)) return false;
        return Objects.equals(idAbonne, that.idAbonne) && Objects.equals(idAbonnement, that.idAbonnement);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idAbonne, idAbonnement);
    }
}
