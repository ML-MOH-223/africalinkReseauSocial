package com.africalink.social.dao;

import com.africalink.social.model.Evenement;
import com.africalink.social.model.ParticipationEvenement;
import com.africalink.social.model.ParticipationEvenementId;
import com.africalink.social.model.Utilisateur;
import com.africalink.social.service.EvenementRepository;
import com.africalink.social.util.DateFormatUtil;
import com.africalink.social.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * DAO pour les événements (`evenements`) et les inscriptions (`participations_evenements`).
 */
public class EvenementDAO implements EvenementRepository {

    public static class EvenementView {
        private final Integer idEvenement;
        private final String nom;
        private final String description;
        private final String metaLieu;
        private final String organisateurCourt;
        private final String jour;
        private final String mois;
        private final String heure;
        private final boolean registered;
        private final boolean past;

        public EvenementView(Integer idEvenement, String nom, String description, String metaLieu,
                             String organisateurCourt, String jour, String mois, String heure,
                             boolean registered, boolean past) {
            this.idEvenement = idEvenement;
            this.nom = nom;
            this.description = description;
            this.metaLieu = metaLieu;
            this.organisateurCourt = organisateurCourt;
            this.jour = jour;
            this.mois = mois;
            this.heure = heure;
            this.registered = registered;
            this.past = past;
        }

        public Integer getIdEvenement() {
            return idEvenement;
        }

        public String getNom() {
            return nom;
        }

        public String getDescription() {
            return description;
        }

        public String getMetaLieu() {
            return metaLieu;
        }

        public String getOrganisateurCourt() {
            return organisateurCourt;
        }

        public String getJour() {
            return jour;
        }

        public String getMois() {
            return mois;
        }

        public String getHeure() {
            return heure;
        }

        public boolean isRegistered() {
            return registered;
        }

        public boolean isPast() {
            return past;
        }
    }

    public List<EvenementView> findAllEvents(Integer currentUserId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Evenement> events = session.createQuery(
                            "FROM Evenement e WHERE e.statut <> 'annule' ORDER BY e.dateDebut ASC",
                            Evenement.class)
                    .list();
            return toViews(session, events, currentUserId);
        }
    }

    public List<EvenementView> findUpcomingEvents(Integer currentUserId, int limit) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Evenement> events = session.createQuery(
                            "FROM Evenement e WHERE e.statut IN ('publie', 'brouillon') "
                                    + "ORDER BY e.dateDebut ASC",
                            Evenement.class)
                    .setMaxResults(limit)
                    .list();
            return toViews(session, events, currentUserId);
        }
    }

    public List<EvenementView> findUserEvents(Integer userId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Evenement> events = session.createQuery(
                            "FROM Evenement e WHERE e.organisateur.idUtilisateur = :uid OR e.idEvenement IN "
                                    + "(SELECT pe.id.idEvenement FROM ParticipationEvenement pe "
                                    + "WHERE pe.id.idUtilisateur = :uid AND pe.statut <> 'annule') "
                                    + "ORDER BY e.dateDebut ASC",
                            Evenement.class)
                    .setParameter("uid", userId)
                    .list();
            return toViews(session, events, userId);
        }
    }

    public void createEvent(Integer organizerId, String nom, String description,
                            String lieu, String urlEnLigne, LocalDateTime dateDebut, LocalDateTime dateFin) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Evenement e = new Evenement();
            e.setOrganisateur(session.getReference(Utilisateur.class, organizerId));
            e.setNom(nom.trim());
            e.setDescription(description == null || description.isBlank() ? null : description.trim());
            e.setLieu(lieu == null || lieu.isBlank() ? null : lieu.trim());
            e.setUrlEnLigne(urlEnLigne == null || urlEnLigne.isBlank() ? null : urlEnLigne.trim());
            e.setDateDebut(dateDebut);
            e.setDateFin(dateFin);
            e.setStatut("publie");
            session.persist(e);
            session.flush();

            ParticipationEvenement p = new ParticipationEvenement(e.getIdEvenement(), organizerId, "inscrit");
            session.persist(p);
            tx.commit();
        } catch (RuntimeException ex) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    public void toggleParticipation(Integer eventId, Integer userId) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            ParticipationEvenementId id = new ParticipationEvenementId(eventId, userId);
            ParticipationEvenement existing = session.get(ParticipationEvenement.class, id);
            if (existing != null) {
                session.remove(existing);
            } else {
                session.persist(new ParticipationEvenement(eventId, userId, "inscrit"));
            }
            tx.commit();
        } catch (RuntimeException ex) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    private List<EvenementView> toViews(Session session, List<Evenement> events, Integer currentUserId) {
        if (events.isEmpty()) {
            return List.of();
        }
        List<Integer> ids = new ArrayList<>();
        for (Evenement e : events) {
            ids.add(e.getIdEvenement());
        }

        Set<Integer> registeredIds = new HashSet<>(session.createQuery(
                        "SELECT pe.id.idEvenement FROM ParticipationEvenement pe "
                                + "WHERE pe.id.idEvenement IN (:eids) AND pe.id.idUtilisateur = :uid "
                                + "AND pe.statut <> 'annule'",
                        Integer.class)
                .setParameterList("eids", ids)
                .setParameter("uid", currentUserId)
                .list());

        LocalDateTime now = LocalDateTime.now();
        List<EvenementView> result = new ArrayList<>();
        for (Evenement e : events) {
            Utilisateur org = e.getOrganisateur();
            String orgShort = org.getPrenom() + " "
                    + (org.getNom() != null && !org.getNom().isEmpty() ? org.getNom().substring(0, 1).toUpperCase() + "." : "");

            String lieu = e.getLieu();
            String url = e.getUrlEnLigne();
            String meta;
            if (lieu != null && !lieu.isBlank()) {
                meta = lieu + " · " + DateFormatUtil.formatHour(e.getDateDebut());
            } else if (url != null && !url.isBlank()) {
                meta = "En ligne · lien communiqué aux inscrits";
            } else {
                meta = DateFormatUtil.formatHour(e.getDateDebut());
            }

            boolean past = "termine".equals(e.getStatut())
                    || (e.getDateFin() != null && e.getDateFin().isBefore(now));

            result.add(new EvenementView(
                    e.getIdEvenement(),
                    e.getNom(),
                    e.getDescription() != null ? e.getDescription() : "",
                    meta,
                    orgShort.trim(),
                    DateFormatUtil.formatDay(e.getDateDebut()),
                    DateFormatUtil.formatMonthShort(e.getDateDebut()),
                    DateFormatUtil.formatHour(e.getDateDebut()),
                    registeredIds.contains(e.getIdEvenement()),
                    past));
        }
        return result;
    }
}
