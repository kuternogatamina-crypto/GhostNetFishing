package de.sheasepherd.ghostnet.controller;

import java.io.Serializable;
import java.util.List;

import de.sheasepherd.ghostnet.dao.GeisternetzDao;
import de.sheasepherd.ghostnet.model.Geisternetz;
import de.sheasepherd.ghostnet.util.AktionNichtMoeglichException;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

/** Netze, die die angemeldete Person birgt. */
@Named
@ViewScoped
public class MeineBergungenController implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private GeisternetzDao netzDao;

    @Inject
    private Anmeldung anmeldung;

    private List<Geisternetz> netze = List.of();

    @PostConstruct
    public void laden() {
        if (anmeldung.isAngemeldet()) {
            netze = netzDao.netzeVon(anmeldung.getPerson().getId());
        }
    }

    // ohne Anmeldung direkt zur Login-Seite
    public String pruefeAnmeldung() {
        if (anmeldung.isAngemeldet()) {
            return null;
        }
        FacesContext ctx = FacesContext.getCurrentInstance();
        ctx.getExternalContext().getFlash().setKeepMessages(true);
        ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                "Bitte melde dich an, um deine Bergungen zu sehen.", null));
        return "/login?faces-redirect=true&ziel=meineBergungen";
    }

    public void alsGeborgenMelden(Long netzId) {
        FacesContext ctx = FacesContext.getCurrentInstance();
        try {
            netzDao.alsGeborgenMelden(netzId, anmeldung.getPerson().getId());
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Netz " + netzId + " ist als geborgen gemeldet. Danke!", null));
        } catch (AktionNichtMoeglichException e) {
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null));
        }
        laden();
    }

    public List<Geisternetz> getNetze() {
        return netze;
    }
}
