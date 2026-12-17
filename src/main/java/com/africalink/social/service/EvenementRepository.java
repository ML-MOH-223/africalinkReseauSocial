package com.africalink.social.service;

import com.africalink.social.dto.EvenementView;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Contrat d'accès aux données des événements, découplant {@link EvenementService} d'Hibernate.
 */
public interface EvenementRepository {

    List<EvenementView> findAllEvents(Integer currentUserId);

    List<EvenementView> findUpcomingEvents(Integer currentUserId, int limit);

    List<EvenementView> findUserEvents(Integer userId);

    void createEvent(Integer organizerId, String nom, String description,
                     String lieu, String urlEnLigne, LocalDateTime dateDebut, LocalDateTime dateFin);

    void toggleParticipation(Integer eventId, Integer userId);
}
