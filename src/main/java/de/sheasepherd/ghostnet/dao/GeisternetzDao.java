package de.sheasepherd.ghostnet.dao;

import java.util.List;

import de.sheasepherd.ghostnet.model.Geisternetz;
import de.sheasepherd.ghostnet.model.NetzStatus;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

/**
 * Datenbankzugriff fuer Geisternetze.
 */
@ApplicationScoped
public class GeisternetzDao {

    @Inject
    private JpaProducer jpa;

    /** Speichert ein neues Netz zusammen mit einer neuen meldenden Person. */
    public void speichern(Geisternetz netz) {
        EntityManager em = jpa.erzeugeEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            if (netz.getMeldendePerson() != null) {
                em.persist(netz.getMeldendePerson());
            }
            em.persist(netz);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    /** Alle Netze, die neuesten zuerst. */
    public List<Geisternetz> alle() {
        EntityManager em = jpa.erzeugeEntityManager();
        try {
            return em.createQuery(
                    "SELECT n FROM Geisternetz n ORDER BY n.gemeldetAm DESC", Geisternetz.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /** Anzahl der Netze mit dem angegebenen Status. */
    public long anzahl(NetzStatus status) {
        EntityManager em = jpa.erzeugeEntityManager();
        try {
            return em.createQuery(
                    "SELECT COUNT(n) FROM Geisternetz n WHERE n.status = :status", Long.class)
                    .setParameter("status", status)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }
}
