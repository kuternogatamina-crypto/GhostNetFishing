package de.sheasepherd.ghostnet.controller;

import de.sheasepherd.ghostnet.dao.GeisternetzDao;
import de.sheasepherd.ghostnet.model.Geisternetz;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

/** Story 1: Geisternetz melden. */
@Named
@RequestScoped
public class MeldenController {

    @Inject
    private GeisternetzDao netzDao;

    @Inject
    private Anmeldung anmeldung;

    private Double breitengrad;
    private Double laengengrad;
    private Integer geschaetzteGroesse;
    private boolean anonym = true;

    public String melden() {
        FacesContext ctx = FacesContext.getCurrentInstance();

        if (!anonym && !anmeldung.isAngemeldet()) {
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Um mit deinem Namen zu melden, melde dich bitte an oder registriere dich.", null));
            return null;
        }

        Geisternetz netz = new Geisternetz();
        netz.setBreitengrad(breitengrad);
        netz.setLaengengrad(laengengrad);
        netz.setGeschaetzteGroesse(geschaetzteGroesse);
        if (!anonym) {
            netz.setMeldendePerson(anmeldung.getPerson());
        }
        netzDao.speichern(netz);

        ctx.getExternalContext().getFlash().setKeepMessages(true);
        ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                "Vielen Dank! Das Geisternetz wurde gemeldet.", null));
        return "netze?faces-redirect=true";
    }

    public Double getBreitengrad() { return breitengrad; }
    public void setBreitengrad(Double breitengrad) { this.breitengrad = breitengrad; }

    public Double getLaengengrad() { return laengengrad; }
    public void setLaengengrad(Double laengengrad) { this.laengengrad = laengengrad; }

    public Integer getGeschaetzteGroesse() { return geschaetzteGroesse; }
    public void setGeschaetzteGroesse(Integer geschaetzteGroesse) { this.geschaetzteGroesse = geschaetzteGroesse; }

    public boolean isAnonym() { return anonym; }
    public void setAnonym(boolean anonym) { this.anonym = anonym; }

}
