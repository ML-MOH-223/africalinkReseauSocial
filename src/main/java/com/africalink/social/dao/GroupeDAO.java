package com.africalink.social.dao;

import com.africalink.social.model.Groupe;
import com.africalink.social.model.MembreGroupe;
import com.africalink.social.model.MembreGroupeId;
import com.africalink.social.model.Utilisateur;
import com.africalink.social.service.GroupeRepository;
import com.africalink.social.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * DAO pour les groupes (`groupes`) et leurs membres (`membres_groupes`).
 */
public class GroupeDAO implements GroupeRepository {

    public static class GroupeView {
        private final Integer idGroupe;
        private final String nom;
        private final String description;
        private final String visibilite;
        private final String createurNom;
        private final long membresCount;
        private final boolean member;

        public GroupeView(Integer idGroupe, String nom, String description, String visibilite,
                          String createurNom, long membresCount, boolean member) {
            this.idGroupe = idGroupe;
            this.nom = nom;
            this.description = description;
            this.visibilite = visibilite;
            this.createurNom = createurNom;
            this.membresCount = membresCount;
            this.member = member;
        }

        public Integer getIdGroupe() {
            return idGroupe;
        }

        public String getNom() {
            return nom;
        }

        public String getDescription() {
            return description;
        }

        public String getVisibilite() {
            return visibilite;
        }

        public String getCreateurNom() {
            return createurNom;
        }

        public long getMembresCount() {
            return membresCount;
        }

        public boolean isMember() {
            return member;
        }
    }

    @Override
    public List<GroupeView> findVisibleGroups(Integer currentUserId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Groupe> groupes = session.createQuery(
                            "FROM Groupe g WHERE g.visibilite <> 'prive' "
                                    + "OR g.createur.idUtilisateur = :uid "
                                    + "OR g.idGroupe IN ("
                                    + "  SELECT mg.id.idGroupe FROM MembreGroupe mg WHERE mg.id.idUtilisateur = :uid"
                                    + ") "
                                    + "ORDER BY g.dateCreation DESC, g.idGroupe DESC",
                            Groupe.class)
                    .setParameter("uid", currentUserId)
                    .list();
            return toViews(session, groupes, currentUserId);
        }
    }

    @Override
    public List<GroupeView> findUserGroups(Integer userId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Groupe> groupes = session.createQuery(
                            "FROM Groupe g WHERE g.idGroupe IN "
                                    + "(SELECT mg.id.idGroupe FROM MembreGroupe mg WHERE mg.id.idUtilisateur = :uid) "
                                    + "ORDER BY g.nom ASC",
                            Groupe.class)
                    .setParameter("uid", userId)
                    .list();
            return toViews(session, groupes, userId);
        }
    }

    @Override
    public Optional<GroupeAccessInfo> findGroupAccessInfo(Integer groupId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Groupe g = session.get(Groupe.class, groupId);
            if (g == null) {
                return Optional.empty();
            }
            Integer creatorId = g.getCreateur() != null ? g.getCreateur().getIdUtilisateur() : null;
            return Optional.of(new GroupeAccessInfo(g.getIdGroupe(), g.getVisibilite(), creatorId));
        }
    }

    @Override
    public Optional<String> findMemberRole(Integer groupId, Integer userId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            MembreGroupe existing = session.get(MembreGroupe.class, new MembreGroupeId(groupId, userId));
            return existing == null ? Optional.empty() : Optional.ofNullable(existing.getRole());
        }
    }

    @Override
    public void createGroup(Integer creatorId, String nom, String description, String visibilite) {
        String cleanVis = "prive".equals(visibilite) ? "prive" : "public";
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Groupe g = new Groupe();
            g.setCreateur(session.getReference(Utilisateur.class, creatorId));
            g.setNom(nom.trim());
            g.setDescription(description == null || description.isBlank() ? null : description.trim());
            g.setVisibilite(cleanVis);
            session.persist(g);
            session.flush();

            MembreGroupe admin = new MembreGroupe(g.getIdGroupe(), creatorId, "administrateur");
            session.persist(admin);
            tx.commit();
        } catch (RuntimeException ex) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    @Override
    public void addMember(Integer groupId, Integer userId, String role) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            MembreGroupeId id = new MembreGroupeId(groupId, userId);
            if (session.get(MembreGroupe.class, id) == null) {
                session.persist(new MembreGroupe(groupId, userId, role));
            }
            tx.commit();
        } catch (RuntimeException ex) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    @Override
    public void removeMember(Integer groupId, Integer userId) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            MembreGroupe existing = session.get(MembreGroupe.class, new MembreGroupeId(groupId, userId));
            if (existing != null) {
                session.remove(existing);
            }
            tx.commit();
        } catch (RuntimeException ex) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    private List<GroupeView> toViews(Session session, List<Groupe> groupes, Integer currentUserId) {
        if (groupes.isEmpty()) {
            return List.of();
        }
        List<Integer> groupIds = new ArrayList<>();
        for (Groupe g : groupes) {
            groupIds.add(g.getIdGroupe());
        }

        Map<Integer, Long> memberCounts = new HashMap<>();
        List<Object[]> rows = session.createQuery(
                        "SELECT mg.id.idGroupe, COUNT(mg) FROM MembreGroupe mg "
                                + "WHERE mg.id.idGroupe IN (:gids) GROUP BY mg.id.idGroupe",
                        Object[].class)
                .setParameterList("gids", groupIds)
                .list();
        for (Object[] row : rows) {
            memberCounts.put((Integer) row[0], (Long) row[1]);
        }

        Set<Integer> myGroupIds = new HashSet<>(session.createQuery(
                        "SELECT mg.id.idGroupe FROM MembreGroupe mg "
                                + "WHERE mg.id.idGroupe IN (:gids) AND mg.id.idUtilisateur = :uid",
                        Integer.class)
                .setParameterList("gids", groupIds)
                .setParameter("uid", currentUserId)
                .list());

        List<GroupeView> result = new ArrayList<>();
        for (Groupe g : groupes) {
            result.add(new GroupeView(
                    g.getIdGroupe(),
                    g.getNom(),
                    g.getDescription() != null ? g.getDescription() : "Espace d'échange de la communauté AfricaLink-Social.",
                    g.getVisibilite(),
                    g.getCreateur().getNomComplet(),
                    memberCounts.getOrDefault(g.getIdGroupe(), 0L),
                    myGroupIds.contains(g.getIdGroupe())));
        }
        return result;
    }
}
