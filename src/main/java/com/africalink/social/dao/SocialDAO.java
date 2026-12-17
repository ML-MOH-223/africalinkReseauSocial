package com.africalink.social.dao;

import com.africalink.social.dto.SuggestionView;
import com.africalink.social.model.Abonnement;
import com.africalink.social.model.AbonnementId;
import com.africalink.social.model.ProfilSocial;
import com.africalink.social.model.StatutUtilisateur;
import com.africalink.social.model.Utilisateur;
import com.africalink.social.service.SocialRepository;
import com.africalink.social.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * DAO pour les profils sociaux (`profils_sociaux`) et les abonnements (`abonnements`).
 */
public class SocialDAO implements SocialRepository {

    public ProfilSocial findOrCreateProfil(Utilisateur utilisateur) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            ProfilSocial existing = session.createQuery(
                            "FROM ProfilSocial ps WHERE ps.utilisateur.idUtilisateur = :uid",
                            ProfilSocial.class)
                    .setParameter("uid", utilisateur.getIdUtilisateur())
                    .uniqueResult();
            if (existing != null) {
                return existing;
            }
        }

        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Utilisateur managedUser = session.get(Utilisateur.class, utilisateur.getIdUtilisateur());
            ProfilSocial profil = new ProfilSocial();
            profil.setUtilisateur(managedUser);
            profil.setPseudo(generateUniquePseudo(session, managedUser));
            profil.setPaysAffiche(managedUser.getPays());
            profil.setBiographie("Membre de la communauté AfricaLink-Social.");
            session.persist(profil);
            tx.commit();
            return profil;
        } catch (RuntimeException ex) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    @Override
    public boolean isPseudoTakenByOther(String pseudo, Integer currentUserId) {
        if (pseudo == null || pseudo.isBlank()) {
            return false;
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long duplicate = session.createQuery(
                            "SELECT COUNT(ps.idProfilSocial) FROM ProfilSocial ps "
                                    + "WHERE LOWER(ps.pseudo) = LOWER(:pseudo) AND ps.utilisateur.idUtilisateur <> :uid",
                            Long.class)
                    .setParameter("pseudo", pseudo.trim())
                    .setParameter("uid", currentUserId)
                    .uniqueResult();
            return duplicate != null && duplicate > 0;
        }
    }

    @Override
    public Utilisateur updateProfil(Integer userId, String prenom, String nom,
                                    String pseudo, String pays, String biographie) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Utilisateur user = session.get(Utilisateur.class, userId);
            if (prenom != null && !prenom.isBlank()) {
                user.setPrenom(prenom.trim());
            }
            if (nom != null && !nom.isBlank()) {
                user.setNom(nom.trim());
            }
            if (pays != null && !pays.isBlank()) {
                user.setPays(pays.trim());
            }

            ProfilSocial profil = session.createQuery(
                            "FROM ProfilSocial ps WHERE ps.utilisateur.idUtilisateur = :uid",
                            ProfilSocial.class)
                    .setParameter("uid", userId)
                    .uniqueResult();
            if (profil == null) {
                profil = new ProfilSocial();
                profil.setUtilisateur(user);
                profil.setPseudo(generateUniquePseudo(session, user));
            }
            if (pseudo != null && !pseudo.isBlank()) {
                String cleanPseudo = pseudo.trim().replaceFirst("^@", "");
                Long duplicate = session.createQuery(
                                "SELECT COUNT(ps.idProfilSocial) FROM ProfilSocial ps "
                                        + "WHERE LOWER(ps.pseudo) = LOWER(:pseudo) AND ps.utilisateur.idUtilisateur <> :uid",
                                Long.class)
                        .setParameter("pseudo", cleanPseudo)
                        .setParameter("uid", userId)
                        .uniqueResult();
                if (duplicate != null && duplicate == 0) {
                    profil.setPseudo(cleanPseudo);
                }
            }
            if (pays != null && !pays.isBlank()) {
                profil.setPaysAffiche(pays.trim());
            }
            if (biographie != null) {
                profil.setBiographie(biographie.trim());
            }

            session.merge(user);
            if (profil.getIdProfilSocial() == null) {
                session.persist(profil);
            } else {
                session.merge(profil);
            }
            tx.commit();
            return user;
        } catch (RuntimeException ex) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    public ProfilSocial updatePhotoProfil(Integer userId, String photoUrl) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Utilisateur user = session.get(Utilisateur.class, userId);
            ProfilSocial profil = session.createQuery(
                            "FROM ProfilSocial ps WHERE ps.utilisateur.idUtilisateur = :uid",
                            ProfilSocial.class)
                    .setParameter("uid", userId)
                    .uniqueResult();
            if (profil == null) {
                profil = new ProfilSocial();
                profil.setUtilisateur(user);
                profil.setPseudo(generateUniquePseudo(session, user));
                profil.setPaysAffiche(user.getPays());
            }
            profil.setPhotoProfil(photoUrl);
            if (profil.getIdProfilSocial() == null) {
                session.persist(profil);
            } else {
                session.merge(profil);
            }
            tx.commit();
            return profil;
        } catch (RuntimeException ex) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    public long countFollowers(Integer userId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long count = session.createQuery(
                            "SELECT COUNT(a) FROM Abonnement a WHERE a.id.idAbonnement = :uid",
                            Long.class)
                    .setParameter("uid", userId)
                    .uniqueResult();
            return count == null ? 0L : count;
        }
    }

    public long countFollowing(Integer userId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long count = session.createQuery(
                            "SELECT COUNT(a) FROM Abonnement a WHERE a.id.idAbonne = :uid",
                            Long.class)
                    .setParameter("uid", userId)
                    .uniqueResult();
            return count == null ? 0L : count;
        }
    }

    @Override
    public boolean isFollowing(Integer followerId, Integer targetId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Abonnement.class, new AbonnementId(followerId, targetId)) != null;
        }
    }

    @Override
    public boolean isActiveUser(Integer userId) {
        if (userId == null) {
            return false;
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Utilisateur user = session.get(Utilisateur.class, userId);
            return user != null && user.getStatut() == StatutUtilisateur.actif;
        }
    }

    @Override
    public void addFollow(Integer followerId, Integer targetId) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            AbonnementId id = new AbonnementId(followerId, targetId);
            if (session.get(Abonnement.class, id) == null) {
                session.persist(new Abonnement(followerId, targetId));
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
    public void removeFollow(Integer followerId, Integer targetId) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Abonnement existing = session.get(Abonnement.class, new AbonnementId(followerId, targetId));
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

    @Override
    public List<SuggestionView> findSuggestions(Integer currentUserId, int limit) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Utilisateur> users = session.createQuery(
                            "FROM Utilisateur u WHERE u.idUtilisateur <> :uid AND u.statut = :actif "
                                    + "ORDER BY u.idUtilisateur ASC",
                            Utilisateur.class)
                    .setParameter("uid", currentUserId)
                    .setParameter("actif", StatutUtilisateur.actif)
                    .setMaxResults(limit)
                    .list();

            Set<Integer> followingIds = new HashSet<>(session.createQuery(
                            "SELECT a.id.idAbonnement FROM Abonnement a WHERE a.id.idAbonne = :uid",
                            Integer.class)
                    .setParameter("uid", currentUserId)
                    .list());

            List<SuggestionView> list = new ArrayList<>();
            for (Utilisateur u : users) {
                String nomCourt = u.getPrenom() + " "
                        + (u.getNom() != null && !u.getNom().isEmpty() ? u.getNom().substring(0, 1).toUpperCase() + "." : "");
                list.add(new SuggestionView(
                        u.getIdUtilisateur(),
                        nomCourt.trim(),
                        u.getInitiales(),
                        followingIds.contains(u.getIdUtilisateur())));
            }
            return list;
        }
    }

    private String generateUniquePseudo(Session session, Utilisateur user) {
        String base = (user.getPrenom() + "_" + (user.getNom().isEmpty() ? "u" : user.getNom().substring(0, 1)))
                .toLowerCase()
                .replaceAll("[^a-z0-9_]", "");
        if (base.isEmpty()) {
            base = "membre";
        }
        String candidate = base;
        int suffix = 1;
        while (true) {
            Long count = session.createQuery(
                            "SELECT COUNT(ps.idProfilSocial) FROM ProfilSocial ps WHERE LOWER(ps.pseudo) = LOWER(:p)",
                            Long.class)
                    .setParameter("p", candidate)
                    .uniqueResult();
            if (count == null || count == 0) {
                return candidate;
            }
            candidate = base + "_" + suffix++;
        }
    }
}
