package de.sheasepherd.ghostnet.controller;

import de.sheasepherd.ghostnet.dao.PersonDao;
import de.sheasepherd.ghostnet.model.Person;
import de.sheasepherd.ghostnet.util.PasswortHasher;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.persistence.PersistenceException;

/**
 * Registrierung fuer bergende Personen mit Name, Telefon, Benutzername und Passwort.
 */
@Named
@RequestScoped
public class RegistrierungController {

    private static final int MIN_PASSWORT_LAENGE = 8;

    @Inject
    private PersonDao personDao;

    @Inject
    private Anmeldung anmeldung;

    private String name;
    private String telefon;
    private String benutzername;
    private String passwort;
    private String passwortWiederholung;

    public String registrieren() {
        FacesContext ctx = FacesContext.getCurrentInstance();
        String b = benutzername.trim();

        if (passwort == null || passwort.length() < MIN_PASSWORT_LAENGE) {
            return fehler(ctx, "Das Passwort muss mindestens " + MIN_PASSWORT_LAENGE + " Zeichen lang sein.");
        }
        if (!passwort.equals(passwortWiederholung)) {
            return fehler(ctx, "Die beiden Passwörter stimmen nicht überein.");
        }
        if (personDao.findeNachBenutzername(b) != null) {
            return fehler(ctx, "Dieser Benutzername ist schon vergeben.");
        }

        Person person = new Person(name.trim(), telefon.trim());
        person.setBenutzername(b);
        person.setPasswortHash(PasswortHasher.hashen(passwort));
        try {
            personDao.speichern(person);
        } catch (PersistenceException e) {
            // z. B. wenn sich gleichzeitig jemand mit demselben Namen registriert hat
            return fehler(ctx, "Dieser Benutzername ist schon vergeben.");
        }

        anmeldung.anmelden(person);
        ctx.getExternalContext().getFlash().setKeepMessages(true);
        ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                "Registrierung erfolgreich. Du bist jetzt angemeldet.", null));
        return "/netze?faces-redirect=true";
    }

    private static String fehler(FacesContext ctx, String text) {
        ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, text, null));
        return null;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getTelefon() { return telefon; }
    public void setTelefon(String telefon) { this.telefon = telefon; }

    public String getBenutzername() { return benutzername; }
    public void setBenutzername(String benutzername) { this.benutzername = benutzername; }

    public String getPasswort() { return passwort; }
    public void setPasswort(String passwort) { this.passwort = passwort; }

    public String getPasswortWiederholung() { return passwortWiederholung; }
    public void setPasswortWiederholung(String passwortWiederholung) { this.passwortWiederholung = passwortWiederholung; }
}
