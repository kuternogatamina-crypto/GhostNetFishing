package de.sheasepherd.ghostnet.controller;

import de.sheasepherd.ghostnet.dao.GeisternetzDao;
import de.sheasepherd.ghostnet.model.Geisternetz;
import de.sheasepherd.ghostnet.model.Person;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

/**
 * User Story 1: Ein Geisternetz melden, anonym oder mit Name und Telefon.
 */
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
    private String name;
    private String telefon;

    public String melden() {
        FacesContext ctx = FacesContext.getCurrentInstance();

        boolean mitKonto = !anonym && anmeldung.isAngemeldet();

        if (!anonym && !mitKonto && (istLeer(name) || istLeer(telefon))) {
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Bitte Name und Telefonnummer angeben oder anonym melden.", null));
            return null;
        }

        Geisternetz netz = new Geisternetz();
        netz.setBreitengrad(breitengrad);
        netz.setLaengengrad(laengengrad);
        netz.setGeschaetzteGroesse(geschaetzteGroesse);
        if (mitKonto) {
            netz.setMeldendePerson(anmeldung.getPerson());
        } else if (!anonym) {
            netz.setMeldendePerson(new Person(name.trim(), telefon.trim()));
        }
        netzDao.speichern(netz);

        ctx.getExternalContext().getFlash().setKeepMessages(true);
        ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                "Vielen Dank! Das Geisternetz wurde gemeldet.", null));
        return "netze?faces-redirect=true";
    }

    private static boolean istLeer(String s) {
        return s == null || s.isBlank();
    }

    public Double getBreitengrad() { return breitengrad; }
    public void setBreitengrad(Double breitengrad) { this.breitengrad = breitengrad; }

    public Double getLaengengrad() { return laengengrad; }
    public void setLaengengrad(Double laengengrad) { this.laengengrad = laengengrad; }

    public Integer getGeschaetzteGroesse() { return geschaetzteGroesse; }
    public void setGeschaetzteGroesse(Integer geschaetzteGroesse) { this.geschaetzteGroesse = geschaetzteGroesse; }

    public boolean isAnonym() { return anonym; }
    public void setAnonym(boolean anonym) { this.anonym = anonym; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getTelefon() { return telefon; }
    public void setTelefon(String telefon) { this.telefon = telefon; }
}
