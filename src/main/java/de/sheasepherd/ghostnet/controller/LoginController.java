package de.sheasepherd.ghostnet.controller;

import de.sheasepherd.ghostnet.dao.PersonDao;
import de.sheasepherd.ghostnet.model.Person;
import de.sheasepherd.ghostnet.util.PasswortHasher;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

/**
 * Anmeldung mit Benutzername und Passwort.
 */
@Named
@RequestScoped
public class LoginController {

    @Inject
    private PersonDao personDao;

    @Inject
    private Anmeldung anmeldung;

    private String benutzername;
    private String passwort;

    public String anmelden() {
        FacesContext ctx = FacesContext.getCurrentInstance();
        Person person = personDao.findeNachBenutzername(benutzername == null ? "" : benutzername.trim());

        if (person == null || !PasswortHasher.pruefen(passwort, person.getPasswortHash())) {
            // Bewusst keine Angabe, ob der Benutzername oder das Passwort falsch war
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Benutzername oder Passwort ist falsch.", null));
            return null;
        }

        anmeldung.anmelden(person);
        ctx.getExternalContext().getFlash().setKeepMessages(true);
        ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                "Willkommen, " + person.getName() + "!", null));
        return "/netze?faces-redirect=true";
    }

    public String getBenutzername() { return benutzername; }
    public void setBenutzername(String benutzername) { this.benutzername = benutzername; }

    public String getPasswort() { return passwort; }
    public void setPasswort(String passwort) { this.passwort = passwort; }
}
