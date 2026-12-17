package com.africalink.social.service;

import com.africalink.social.dao.EvenementDAO;
import com.africalink.social.dto.EvenementView;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Service métier des événements : validation des formulaires, parsing de dates et orchestrations DAO.
 */
public class EvenementService {

    private static final DateTimeFormatter FR_DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final EvenementRepository evenementRepository;

    public EvenementService() {
        this(new EvenementDAO());
    }

    public EvenementService(EvenementRepository evenementRepository) {
        this.evenementRepository = evenementRepository;
    }

    public List<EvenementView> listAllEvents(Integer currentUserId) {
        return evenementRepository.findAllEvents(currentUserId);
    }

    public List<EvenementView> listUpcomingEvents(Integer currentUserId, int limit) {
        return evenementRepository.findUpcomingEvents(currentUserId, limit);
    }

    public List<EvenementView> listUserEvents(Integer userId) {
        return evenementRepository.findUserEvents(userId);
    }

    public void toggleParticipation(Integer eventId, Integer userId) {
        if (eventId == null || userId == null) {
            return;
        }
        evenementRepository.toggleParticipation(eventId, userId);
    }

    /**
     * Valide les données de création d'un événement et le crée en base.
     *
     * @return le nom nettoyé de l'événement créé
     */
    public String createEvent(Integer organizerId, String rawNom, String rawDescription,
                              String rawLieu, String rawLienEnLigne,
                              String rawDebut, String rawFin) throws BusinessException {
        String nom = trim(rawNom);
        String description = trim(rawDescription);
        String lieu = trim(rawLieu);
        String lienEnLigne = trim(rawLienEnLigne);
        LocalDateTime debut = parseDateTime(rawDebut);
        LocalDateTime fin = parseDateTime(rawFin);

        if (nom.isEmpty()) {
            throw new BusinessException("Le nom de l'événement est obligatoire.");
        }
        if (lieu.isEmpty() && lienEnLigne.isEmpty()) {
            throw new BusinessException("Indiquez un lieu ou un lien en ligne.");
        }
        if (debut == null) {
            throw new BusinessException("Date de début invalide (format attendu : JJ/MM/AAAA HH:MM).");
        }
        if (fin != null && fin.isBefore(debut)) {
            throw new BusinessException("La date de fin doit être postérieure ou égale à la date de début.");
        }

        evenementRepository.createEvent(organizerId, nom, description, lieu, lienEnLigne, debut, fin);
        return nom;
    }

    public static LocalDateTime parseDateTime(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        String value = raw.trim();
        try {
            return LocalDateTime.parse(value, FR_DATE_TIME);
        } catch (DateTimeParseException ignored) {
            try {
                return LocalDateTime.parse(value);
            } catch (DateTimeParseException ex) {
                return null;
            }
        }
    }

    private static String trim(String raw) {
        return raw == null ? "" : raw.trim();
    }
}
