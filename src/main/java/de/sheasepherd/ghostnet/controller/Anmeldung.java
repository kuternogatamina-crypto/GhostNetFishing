package de.sheasepherd.ghostnet.controller;

import java.io.Serializable;

import de.sheasepherd.ghostnet.model.Person;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Merkt sich fuer die Dauer der Sitzung, wer angemeldet ist.
 */
@Named
@SessionScoped
public class Anmeldung implements Serializable {

    private static final long serialVersionUID = 1L;

    private Person person;

    /** Meldet die Person an und vergibt eine neue Sitzungs-ID (Schutz vor Session Fixation). */
    public void anmelden(Person person) {
        ExternalContext ext = FacesContext.getCurrentInstance().getExternalContext();
        ((HttpServletRequest) ext.getRequest()).changeSessionId();
        this.person = person;
    }

    public String abmelden() {
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "/index?faces-redirect=true";
    }

    public boolean isAngemeldet() {
        return person != null;
    }

    public Person getPerson() {
        return person;
    }
}
