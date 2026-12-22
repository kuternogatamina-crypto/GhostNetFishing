package de.sheasepherd.ghostnet.dao;

import java.util.List;

import de.sheasepherd.ghostnet.model.Person;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

/**
 * Datenbankzugriff fuer Personen.
 */
@ApplicationScoped
public class PersonDao {

    @Inject
    private JpaProducer jpa;

    public Person findeNachBenutzername(String benutzername) {
        EntityManager em = jpa.erzeugeEntityManager();
        try {
            List<Person> treffer = em.createQuery(
                    "SELECT p FROM Person p WHERE LOWER(p.benutzername) = LOWER(:b)", Person.class)
                    .setParameter("b", benutzername)
                    .getResultList();
            return treffer.isEmpty() ? null : treffer.get(0);
        } finally {
            em.close();
        }
    }

    public void speichern(Person person) {
        EntityManager em = jpa.erzeugeEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(person);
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
}
