package de.sheasepherd.ghostnet.util;

import de.sheasepherd.ghostnet.dao.GeisternetzDao;
import de.sheasepherd.ghostnet.dao.PersonDao;
import de.sheasepherd.ghostnet.model.Geisternetz;
import de.sheasepherd.ghostnet.model.Person;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.Initialized;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;

/** Legt beim Start Testpersonen und Beispielnetze an, falls sie noch fehlen. */
@ApplicationScoped
public class Beispieldaten {

    // gleiches Passwort für alle Testkonten, nur für den Prototyp
    static final String TEST_PASSWORT = "geisternetz";

    @Inject
    private PersonDao personDao;

    @Inject
    private GeisternetzDao netzDao;

    public void anlegen(@Observes @Initialized(ApplicationScoped.class) Object start) {
        Person anna = person("Anna Becker", "0151 2345678", "anna");
        Person ben = person("Ben Schulz", "0160 3456789", "ben");
        Person clara = person("Clara Wagner", "0171 4567890", "clara");

        // Netze nur einmal anlegen, Ben birgt in den Beispielen mit
        if (!netzDao.netzeVon(ben.getId()).isEmpty()) {
            return;
        }
        netz(54.1820, 7.8850, 120, null);

        // Statusänderungen laufen über dieselben Regeln wie in der App
        Long bevorstehend = netz(54.5120, 10.2240, 45, anna);
        netzDao.bergungUebernehmen(bevorstehend, ben.getId());

        Long geborgen = netz(53.9870, 8.1230, 80, null);
        netzDao.bergungUebernehmen(geborgen, clara.getId());
        netzDao.alsGeborgenMelden(geborgen, clara.getId());

        Long verschollen = netz(55.0210, 13.9940, 200, anna);
        netzDao.bergungUebernehmen(verschollen, ben.getId());
        netzDao.alsVerschollenMelden(verschollen, clara.getId());
    }

    private Person person(String name, String telefon, String benutzername) {
        Person vorhanden = personDao.findeNachBenutzername(benutzername);
        if (vorhanden != null) {
            return vorhanden;
        }
        Person p = new Person(name, telefon);
        p.setBenutzername(benutzername);
        p.setPasswortHash(PasswortHasher.hashen(TEST_PASSWORT));
        personDao.speichern(p);
        return p;
    }

    private Long netz(double breite, double laenge, int groesse, Person melder) {
        Geisternetz n = new Geisternetz();
        n.setBreitengrad(breite);
        n.setLaengengrad(laenge);
        n.setGeschaetzteGroesse(groesse);
        n.setMeldendePerson(melder);
        netzDao.speichern(n);
        return n.getId();
    }
}
