package de.sheasepherd.ghostnet.controller;

import java.util.Map;
import java.util.Set;

import de.sheasepherd.ghostnet.dao.PersonDao;
import de.sheasepherd.ghostnet.model.Person;
import de.sheasepherd.ghostnet.util.PasswortHasher;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

/** Anmeldung mit Benutzername und Passwort. */
@Named
@RequestScoped
public class LoginController {

    @Inject
    private PersonDao personDao;

    @Inject
    private Anmeldung anmeldung;

    // nur eigene Seiten als Ziel, keine fremden Adressen
    private static final Set<String> ERLAUBTE_ZIELE = Set.of("melden", "netze", "zuBergen", "meineBergungen", "netz");

    private String benutzername;
    private String passwort;
    private String ziel;
    private Long netzId;

    // Ziel kommt beim Aufruf aus der Adresse, beim Absenden aus versteckten Feldern
    @PostConstruct
    public void zielLesen() {
        Map<String, String> param = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap();
        String z = param.get("ziel");
        ziel = z != null && ERLAUBTE_ZIELE.contains(z) ? z : null;
        try {
            netzId = param.get("id") == null ? null : Long.valueOf(param.get("id"));
        } catch (NumberFormatException e) {
            netzId = null;
        }
    }

    public String anmelden() {
        FacesContext ctx = FacesContext.getCurrentInstance();
        Person person = personDao.findeNachBenutzername(benutzername == null ? "" : benutzername.trim());

        if (person == null || !PasswortHasher.pruefen(passwort, person.getPasswortHash())) {
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Benutzername oder Passwort ist falsch.", null));
            return null;
        }

        anmeldung.anmelden(person);
        ctx.getExternalContext().getFlash().setKeepMessages(true);
        ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                "Willkommen, " + person.getName() + "!", null));
        return zielAdresse();
    }

    private String zielAdresse() {
        if ("netz".equals(ziel) && netzId != null) {
            return "/netz?faces-redirect=true&id=" + netzId;
        }
        if (ziel != null && !"netz".equals(ziel)) {
            return "/" + ziel + "?faces-redirect=true";
        }
        return "/netze?faces-redirect=true";
    }

    public String getBenutzername() { return benutzername; }
    public void setBenutzername(String benutzername) { this.benutzername = benutzername; }

    public String getZiel() { return ziel; }
    public Long getNetzId() { return netzId; }

    public String getPasswort() { return passwort; }
    public void setPasswort(String passwort) { this.passwort = passwort; }
}
