package com.africalink.social.listener;

import com.africalink.social.util.HibernateUtil;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.time.Year;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Préchauffe Hibernate/HikariCP en arrière-plan au démarrage de Tomcat pour des
 * réponses instantanées dès la première requête, et ferme proprement le pool à l'arrêt.
 */
@WebListener
public class AppLifecycleListener implements ServletContextListener {

    private static final Logger LOGGER = Logger.getLogger(AppLifecycleListener.class.getName());

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        sce.getServletContext().setAttribute("currentYear", Year.now().getValue());
        Thread warmup = new Thread(() -> {
            try {
                HibernateUtil.getSessionFactory();
            } catch (RuntimeException ex) {
                LOGGER.log(Level.WARNING, "Préchauffage Hibernate reporté à la première requête", ex);
            }
        }, "africalink-hibernate-warmup");
        warmup.setDaemon(true);
        warmup.start();
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        HibernateUtil.shutdown();
    }
}
