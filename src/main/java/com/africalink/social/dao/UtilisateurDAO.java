package com.africalink.social.dao;

import com.africalink.social.model.Utilisateur;
import com.africalink.social.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.Optional;

/**
 * Couche d'accès aux données (DAO) pour la table `utilisateurs`.
 */
public class UtilisateurDAO {

    public Optional<Utilisateur> findByEmail(String email) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Utilisateur user = session.createQuery(
                            "FROM Utilisateur u WHERE LOWER(u.email) = LOWER(:email)",
                            Utilisateur.class)
                    .setParameter("email", email)
                    .uniqueResult();
            return Optional.ofNullable(user);
        }
    }

    public boolean existsByEmail(String email) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long count = session.createQuery(
                            "SELECT COUNT(u.idUtilisateur) FROM Utilisateur u WHERE LOWER(u.email) = LOWER(:email)",
                            Long.class)
                    .setParameter("email", email)
                    .uniqueResult();
            return count != null && count > 0;
        }
    }

    public Utilisateur save(Utilisateur utilisateur) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(utilisateur);
            tx.commit();
            return utilisateur;
        } catch (RuntimeException ex) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }
}
