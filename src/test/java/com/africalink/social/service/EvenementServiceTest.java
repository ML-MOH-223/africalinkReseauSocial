package com.africalink.social.service;

import com.africalink.social.dao.EvenementDAO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EvenementServiceTest {

    private StubEvenementRepository repository;
    private EvenementService service;

    @BeforeEach
    void setUp() {
        repository = new StubEvenementRepository();
        service = new EvenementService(repository);
    }

    @Test
    void createEventRejectsBlankName() {
        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.createEvent(1, "   ", "Desc", "Lyon", "", "05/12/2026 18:00", ""));
        assertEquals("Le nom de l'événement est obligatoire.", ex.getMessage());
        assertEquals(0, repository.createCalls);
    }

    @Test
    void createEventRejectsMissingLieuAndLienEnLigne() {
        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.createEvent(1, "Rencontre", "Desc", "  ", null, "05/12/2026 18:00", ""));
        assertEquals("Indiquez un lieu ou un lien en ligne.", ex.getMessage());
        assertEquals(0, repository.createCalls);
    }

    @Test
    void createEventRejectsInvalidStartDate() {
        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.createEvent(1, "Rencontre", "Desc", "Lyon", "", "date-invalide", ""));
        assertEquals("Date de début invalide (format attendu : JJ/MM/AAAA HH:MM).", ex.getMessage());
        assertEquals(0, repository.createCalls);
    }

    @Test
    void createEventRejectsEndDateBeforeStartDate() {
        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.createEvent(1, "Rencontre", "Desc", "Lyon", "", "05/12/2026 18:00", "05/12/2026 17:30"));
        assertEquals("La date de fin doit être postérieure ou égale à la date de début.", ex.getMessage());
        assertEquals(0, repository.createCalls);
    }

    @Test
    void createEventAcceptsFrenchDateFormatAndTrimsInputs() throws BusinessException {
        String nom = service.createEvent(
                42, "  Soirée networking  ", "  Rencontre annuelle  ",
                "  Lyon  ", "", "05/12/2026 18:00", "05/12/2026 22:00");

        assertEquals("Soirée networking", nom);
        assertEquals(1, repository.createCalls);
        assertEquals(42, repository.lastOrganizerId);
        assertEquals("Soirée networking", repository.lastNom);
        assertEquals("Rencontre annuelle", repository.lastDescription);
        assertEquals("Lyon", repository.lastLieu);
        assertEquals("", repository.lastUrlEnLigne);
        assertEquals(LocalDateTime.of(2026, 12, 5, 18, 0), repository.lastDebut);
        assertEquals(LocalDateTime.of(2026, 12, 5, 22, 0), repository.lastFin);
    }

    @Test
    void createEventAcceptsIsoDateFormatAndOnlineLinkOnly() throws BusinessException {
        String nom = service.createEvent(
                7, "Webinaire", "", "", "https://meet.example/africalink",
                "2026-12-20T19:30", "");

        assertEquals("Webinaire", nom);
        assertEquals(1, repository.createCalls);
        assertEquals(LocalDateTime.of(2026, 12, 20, 19, 30), repository.lastDebut);
        assertNull(repository.lastFin);
        assertEquals("https://meet.example/africalink", repository.lastUrlEnLigne);
    }

    @Test
    void toggleParticipationIgnoresNullIdsAndDelegatesWhenValid() {
        service.toggleParticipation(null, 5);
        service.toggleParticipation(10, null);
        assertEquals(0, repository.toggleCalls);

        service.toggleParticipation(10, 5);
        assertEquals(1, repository.toggleCalls);
        assertEquals(10, repository.lastToggleEventId);
        assertEquals(5, repository.lastToggleUserId);
    }

    private static class StubEvenementRepository implements EvenementRepository {
        int createCalls;
        Integer lastOrganizerId;
        String lastNom;
        String lastDescription;
        String lastLieu;
        String lastUrlEnLigne;
        LocalDateTime lastDebut;
        LocalDateTime lastFin;

        int toggleCalls;
        Integer lastToggleEventId;
        Integer lastToggleUserId;

        @Override
        public List<EvenementDAO.EvenementView> findAllEvents(Integer currentUserId) {
            return List.of();
        }

        @Override
        public List<EvenementDAO.EvenementView> findUpcomingEvents(Integer currentUserId, int limit) {
            return List.of();
        }

        @Override
        public List<EvenementDAO.EvenementView> findUserEvents(Integer userId) {
            return List.of();
        }

        @Override
        public void createEvent(Integer organizerId, String nom, String description,
                                String lieu, String urlEnLigne, LocalDateTime dateDebut, LocalDateTime dateFin) {
            this.createCalls++;
            this.lastOrganizerId = organizerId;
            this.lastNom = nom;
            this.lastDescription = description;
            this.lastLieu = lieu;
            this.lastUrlEnLigne = urlEnLigne;
            this.lastDebut = dateDebut;
            this.lastFin = dateFin;
        }

        @Override
        public void toggleParticipation(Integer eventId, Integer userId) {
            this.toggleCalls++;
            this.lastToggleEventId = eventId;
            this.lastToggleUserId = userId;
        }
    }
}
