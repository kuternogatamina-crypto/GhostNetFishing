package de.sheasepherd.ghostnet.controller;

import java.io.Serializable;

import de.sheasepherd.ghostnet.dao.GeisternetzDao;
import de.sheasepherd.ghostnet.model.Geisternetz;
import de.sheasepherd.ghostnet.util.AktionNichtMoeglichException;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

/** Detailansicht eines einzelnen Netzes. */
@Named
@ViewScoped
public class NetzDetailController implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private GeisternetzDao netzDao;

    @Inject
    private Anmeldung anmeldung;

    private Long id;
    private Geisternetz netz;

    public void laden() {
        if (id != null) {
            netz = netzDao.finde(id);
        }
    }

    public void bergungUebernehmen() {
        if (!anmeldung.isAngemeldet()) {
            meldung(FacesMessage.SEVERITY_ERROR, "Bitte melde dich an, um eine Bergung zu übernehmen.");
            return;
        }
        try {
            netzDao.bergungUebernehmen(id, anmeldung.getPerson().getId());
            meldung(FacesMessage.SEVERITY_INFO, "Du hast die Bergung übernommen. Danke!");
        } catch (AktionNichtMoeglichException e) {
            meldung(FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
        laden();
    }

    public void alsGeborgenMelden() {
        if (!anmeldung.isAngemeldet()) {
            meldung(FacesMessage.SEVERITY_ERROR, "Bitte melde dich an.");
            return;
        }
        try {
            netzDao.alsGeborgenMelden(id, anmeldung.getPerson().getId());
            meldung(FacesMessage.SEVERITY_INFO, "Das Netz ist als geborgen gemeldet. Danke!");
        } catch (AktionNichtMoeglichException e) {
            meldung(FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
        laden();
    }

    public void alsVerschollenMelden() {
        // nicht anonym möglich
        if (!anmeldung.isAngemeldet()) {
            meldung(FacesMessage.SEVERITY_ERROR, "Bitte melde dich an, um ein Netz als verschollen zu melden.");
            return;
        }
        try {
            netzDao.alsVerschollenMelden(id, anmeldung.getPerson().getId());
            meldung(FacesMessage.SEVERITY_INFO, "Das Netz ist als verschollen gemeldet. Danke für den Hinweis!");
        } catch (AktionNichtMoeglichException e) {
            meldung(FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
        laden();
    }

    private void meldung(FacesMessage.Severity art, String text) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(art, text, null));
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Geisternetz getNetz() { return netz; }
}
