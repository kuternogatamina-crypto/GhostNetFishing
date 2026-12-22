package de.sheasepherd.ghostnet.dao;

import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Haelt die eine EntityManagerFactory der Anwendung.
 * Tomcat bietet keine verwalteten Transaktionen, deshalb erzeugen
 * die DAOs fuer jede Aktion einen eigenen EntityManager.
 */
@ApplicationScoped
public class JpaProducer {

    private EntityManagerFactory emf;

    public synchronized EntityManager erzeugeEntityManager() {
        if (emf == null) {
            emf = Persistence.createEntityManagerFactory("ghostnetPU");
        }
        return emf.createEntityManager();
    }

    @PreDestroy
    public void schliessen() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}
