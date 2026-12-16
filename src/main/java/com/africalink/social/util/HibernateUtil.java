package com.africalink.social.util;

import com.africalink.social.model.Abonnement;
import com.africalink.social.model.Commentaire;
import com.africalink.social.model.Evenement;
import com.africalink.social.model.Fichier;
import com.africalink.social.model.Groupe;
import com.africalink.social.model.MediaPublication;
import com.africalink.social.model.MembreGroupe;
import com.africalink.social.model.ParticipationEvenement;
import com.africalink.social.model.ProfilSocial;
import com.africalink.social.model.Publication;
import com.africalink.social.model.Reaction;
import com.africalink.social.model.Signalement;
import com.africalink.social.model.Utilisateur;
import org.hibernate.SessionFactory;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Initialise et gère la SessionFactory Hibernate 6 à partir de db.properties.
 * Utilise strictement hibernate.hbm2ddl.auto=validate pour ne jamais modifier le schéma existant.
 */
public final class HibernateUtil {

    private static volatile SessionFactory sessionFactory;

    private HibernateUtil() {
    }

    public static SessionFactory getSessionFactory() {
        SessionFactory localRef = sessionFactory;
        if (localRef == null) {
            synchronized (HibernateUtil.class) {
                localRef = sessionFactory;
                if (localRef == null) {
                    sessionFactory = localRef = buildSessionFactory();
                }
            }
        }
        return localRef;
    }

    private static SessionFactory buildSessionFactory() {
        Properties dbProps = loadDbProperties();

        Properties hibernateProps = new Properties();
        hibernateProps.setProperty("hibernate.connection.driver_class",
                dbProps.getProperty("db.driver", "com.mysql.cj.jdbc.Driver"));
        hibernateProps.setProperty("hibernate.connection.url",
                requireProperty(dbProps, "db.url"));
        hibernateProps.setProperty("hibernate.connection.username",
                requireProperty(dbProps, "db.user"));
        hibernateProps.setProperty("hibernate.connection.password",
                dbProps.getProperty("db.password", ""));

        // Pool de connexions haute performance HikariCP + cache des requêtes préparées
        hibernateProps.setProperty("hibernate.connection.provider_class",
                "org.hibernate.hikaricp.internal.HikariCPConnectionProvider");
        hibernateProps.setProperty("hibernate.hikari.minimumIdle", "3");
        hibernateProps.setProperty("hibernate.hikari.maximumPoolSize", "15");
        hibernateProps.setProperty("hibernate.hikari.idleTimeout", "300000");
        hibernateProps.setProperty("hibernate.hikari.connectionTimeout", "10000");
        hibernateProps.setProperty("hibernate.hikari.dataSource.cachePrepStmts", "true");
        hibernateProps.setProperty("hibernate.hikari.dataSource.prepStmtCacheSize", "250");
        hibernateProps.setProperty("hibernate.hikari.dataSource.prepStmtCacheSqlLimit", "2048");
        hibernateProps.setProperty("hibernate.hikari.dataSource.useServerPrepStmts", "true");
        hibernateProps.setProperty("hibernate.jdbc.fetch_size", "50");

        // Validation stricte uniquement : ne jamais créer ni modifier les tables existantes
        hibernateProps.setProperty("hibernate.hbm2ddl.auto", "validate");
        hibernateProps.setProperty("hibernate.show_sql", "false");
        hibernateProps.setProperty("hibernate.format_sql", "false");

        Configuration configuration = new Configuration();
        configuration.setProperties(hibernateProps);
        configuration.addAnnotatedClass(Utilisateur.class);
        configuration.addAnnotatedClass(ProfilSocial.class);
        configuration.addAnnotatedClass(Publication.class);
        configuration.addAnnotatedClass(Fichier.class);
        configuration.addAnnotatedClass(MediaPublication.class);
        configuration.addAnnotatedClass(Commentaire.class);
        configuration.addAnnotatedClass(Reaction.class);
        configuration.addAnnotatedClass(Abonnement.class);
        configuration.addAnnotatedClass(Groupe.class);
        configuration.addAnnotatedClass(MembreGroupe.class);
        configuration.addAnnotatedClass(Evenement.class);
        configuration.addAnnotatedClass(ParticipationEvenement.class);
        configuration.addAnnotatedClass(Signalement.class);

        StandardServiceRegistry serviceRegistry = new StandardServiceRegistryBuilder()
                .applySettings(configuration.getProperties())
                .build();

        try {
            return configuration.buildSessionFactory(serviceRegistry);
        } catch (RuntimeException ex) {
            StandardServiceRegistryBuilder.destroy(serviceRegistry);
            throw ex;
        }
    }

    private static Properties loadDbProperties() {
        Properties props = new Properties();
        try (InputStream in = HibernateUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException(
                        "Fichier db.properties introuvable dans src/main/resources.");
            }
            props.load(in);
            return props;
        } catch (IOException ex) {
            throw new IllegalStateException("Impossible de lire db.properties.", ex);
        }
    }

    private static String requireProperty(Properties props, String key) {
        String value = props.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException("Propriété manquante dans db.properties : " + key);
        }
        return value.trim();
    }

    public static void shutdown() {
        SessionFactory localRef = sessionFactory;
        if (localRef != null && !localRef.isClosed()) {
            localRef.close();
        }
        sessionFactory = null;
    }
}
