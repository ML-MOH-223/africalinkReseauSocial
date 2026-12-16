package com.africalink.social.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "participations_evenements")
public class ParticipationEvenement {

    @EmbeddedId
    private ParticipationEvenementId id;

    @Column(name = "statut", nullable = false, columnDefinition = "enum('interesse','inscrit','present','annule')")
    private String statut = "inscrit";

    @Column(name = "date_inscription", nullable = false, insertable = false, updatable = false)
    private LocalDateTime dateInscription;

    public ParticipationEvenement() {
    }

    public ParticipationEvenement(Integer idEvenement, Integer idUtilisateur, String statut) {
        this.id = new ParticipationEvenementId(idEvenement, idUtilisateur);
        this.statut = statut;
    }

    public ParticipationEvenementId getId() {
        return id;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public LocalDateTime getDateInscription() {
        return dateInscription;
    }
}
