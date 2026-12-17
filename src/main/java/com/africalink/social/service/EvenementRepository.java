package com.africalink.social.service;

import com.africalink.social.dao.EvenementDAO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Contrat d'accès aux données des événements, découplant {@link EvenementService} d'Hibernate.
 */
public interface EvenementRepository {

    List<EvenementDAO.EvenementView> findAllEvents(Integer currentUserId);

    List<EvenementDAO.EvenementView> findUpcomingEvents(Integer currentUserId, int limit);

    List<EvenementDAO.EvenementView> findUserEvents(Integer userId);

    void createEvent(Integer organizerId, String nom, String description,
                     String lieu, String urlEnLigne, LocalDateTime dateDebut, LocalDateTime dateFin);

    void toggleParticipation(Integer eventId, Integer userId);
}
