package de.sheasepherd.ghostnet.dao;

import java.util.List;

import de.sheasepherd.ghostnet.model.Geisternetz;
import de.sheasepherd.ghostnet.model.NetzStatus;
import de.sheasepherd.ghostnet.model.Person;
import de.sheasepherd.ghostnet.util.AktionNichtMoeglichException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.RollbackException;

/** Datenbankzugriff für Geisternetze. */
@ApplicationScoped
public class GeisternetzDao {

    private static final String VERGEBEN =
            "Jemand anderes hat dieses Netz gerade übernommen. Bitte wähle ein anderes Netz.";

    @Inject
    private JpaProducer jpa;

    public void speichern(Geisternetz netz) {
        EntityManager em = jpa.erzeugeEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Person melder = netz.getMeldendePerson();
            if (melder != null) {
                netz.setMeldendePerson(em.getReference(Person.class, melder.getId()));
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

    public void bergungUebernehmen(Long netzId, Long personId) {
        EntityManager em = jpa.erzeugeEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Geisternetz netz = em.find(Geisternetz.class, netzId);
            if (netz != null && netz.getBergendePerson() != null) {
                throw new AktionNichtMoeglichException(VERGEBEN);
            }
            // nur freie, gemeldete Netze
            if (netz == null || netz.getStatus() != NetzStatus.GEMELDET) {
                throw new AktionNichtMoeglichException("Dieses Netz kann nicht mehr übernommen werden.");
            }
            netz.setBergendePerson(em.getReference(Person.class, personId));
            netz.setStatus(NetzStatus.BERGUNG_BEVORSTEHEND);
            tx.commit();
        } catch (RollbackException | OptimisticLockException e) {
            // gleichzeitig von jemand anderem geändert (Version passt nicht mehr)
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new AktionNichtMoeglichException(VERGEBEN);
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public void alsGeborgenMelden(Long netzId, Long personId) {
        EntityManager em = jpa.erzeugeEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Geisternetz netz = em.find(Geisternetz.class, netzId);
            // nur die eingetragene Person, nur vor der Bergung
            if (netz == null || netz.getStatus() != NetzStatus.BERGUNG_BEVORSTEHEND
                    || netz.getBergendePerson() == null
                    || !netz.getBergendePerson().getId().equals(personId)) {
                throw new AktionNichtMoeglichException("Nur die eingetragene Person kann dieses Netz als geborgen melden.");
            }
            netz.setStatus(NetzStatus.GEBORGEN);
            tx.commit();
        } catch (RollbackException | OptimisticLockException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new AktionNichtMoeglichException("Das Netz wurde gerade geändert. Bitte lade die Seite neu.");
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public void alsVerschollenMelden(Long netzId, Long personId) {
        EntityManager em = jpa.erzeugeEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Geisternetz netz = em.find(Geisternetz.class, netzId);
            // nur vor der Bergung möglich
            if (netz == null || (netz.getStatus() != NetzStatus.GEMELDET
                    && netz.getStatus() != NetzStatus.BERGUNG_BEVORSTEHEND)) {
                throw new AktionNichtMoeglichException("Dieses Netz kann nicht mehr als verschollen gemeldet werden.");
            }
            netz.setVerschollenGemeldetVon(em.getReference(Person.class, personId));
            netz.setStatus(NetzStatus.VERSCHOLLEN);
            tx.commit();
        } catch (RollbackException | OptimisticLockException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new AktionNichtMoeglichException("Das Netz wurde gerade geändert. Bitte lade die Seite neu.");
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public Geisternetz finde(Long id) {
        EntityManager em = jpa.erzeugeEntityManager();
        try {
            return em.find(Geisternetz.class, id);
        } finally {
            em.close();
        }
    }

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

    public List<Geisternetz> offeneNetze() {
        EntityManager em = jpa.erzeugeEntityManager();
        try {
            // noch nicht geborgen und nicht verschollen, älteste zuerst
            return em.createQuery(
                    "SELECT n FROM Geisternetz n WHERE n.status IN :status ORDER BY n.gemeldetAm",
                    Geisternetz.class)
                    .setParameter("status", List.of(NetzStatus.GEMELDET, NetzStatus.BERGUNG_BEVORSTEHEND))
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Geisternetz> netzeVon(Long personId) {
        EntityManager em = jpa.erzeugeEntityManager();
        try {
            // alle Netze, die diese Person birgt oder geborgen hat
            return em.createQuery(
                    "SELECT n FROM Geisternetz n WHERE n.bergendePerson.id = :pid ORDER BY n.gemeldetAm",
                    Geisternetz.class)
                    .setParameter("pid", personId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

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
