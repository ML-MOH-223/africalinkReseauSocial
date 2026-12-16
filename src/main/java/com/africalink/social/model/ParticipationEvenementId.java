package com.africalink.social.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class ParticipationEvenementId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "id_evenement", nullable = false)
    private Integer idEvenement;

    @Column(name = "id_utilisateur", nullable = false)
    private Integer idUtilisateur;

    public ParticipationEvenementId() {
    }

    public ParticipationEvenementId(Integer idEvenement, Integer idUtilisateur) {
        this.idEvenement = idEvenement;
        this.idUtilisateur = idUtilisateur;
    }

    public Integer getIdEvenement() {
        return idEvenement;
    }

    public Integer getIdUtilisateur() {
        return idUtilisateur;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ParticipationEvenementId that)) return false;
        return Objects.equals(idEvenement, that.idEvenement) && Objects.equals(idUtilisateur, that.idUtilisateur);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idEvenement, idUtilisateur);
    }
}
