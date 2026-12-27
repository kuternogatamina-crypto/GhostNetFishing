package de.sheasepherd.ghostnet.util;

import de.sheasepherd.ghostnet.dao.PersonDao;
import de.sheasepherd.ghostnet.model.Person;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.Initialized;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;

/** Legt beim Start Testpersonen an, falls sie noch fehlen. */
@ApplicationScoped
public class Beispieldaten {

    // gleiches Passwort für alle Testkonten, nur für den Prototyp
    static final String TEST_PASSWORT = "geisternetz";

    @Inject
    private PersonDao personDao;

    public void anlegen(@Observes @Initialized(ApplicationScoped.class) Object start) {
        person("Anna Becker", "0151 2345678", "anna");
        person("Ben Schulz", "0160 3456789", "ben");
        person("Clara Wagner", "0171 4567890", "clara");
    }

    private void person(String name, String telefon, String benutzername) {
        if (personDao.findeNachBenutzername(benutzername) != null) {
            return;
        }
        Person p = new Person(name, telefon);
        p.setBenutzername(benutzername);
        p.setPasswortHash(PasswortHasher.hashen(TEST_PASSWORT));
        personDao.speichern(p);
    }
}
