package com.africalink.social.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class MembreGroupeId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "id_groupe", nullable = false)
    private Integer idGroupe;

    @Column(name = "id_utilisateur", nullable = false)
    private Integer idUtilisateur;

    public MembreGroupeId() {
    }

    public MembreGroupeId(Integer idGroupe, Integer idUtilisateur) {
        this.idGroupe = idGroupe;
        this.idUtilisateur = idUtilisateur;
    }

    public Integer getIdGroupe() {
        return idGroupe;
    }

    public Integer getIdUtilisateur() {
        return idUtilisateur;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MembreGroupeId that)) return false;
        return Objects.equals(idGroupe, that.idGroupe) && Objects.equals(idUtilisateur, that.idUtilisateur);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idGroupe, idUtilisateur);
    }
}
