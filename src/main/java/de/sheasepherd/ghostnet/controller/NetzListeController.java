package de.sheasepherd.ghostnet.controller;

import java.util.List;

import de.sheasepherd.ghostnet.dao.GeisternetzDao;
import de.sheasepherd.ghostnet.model.Geisternetz;
import de.sheasepherd.ghostnet.model.NetzStatus;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

/**
 * Liste aller Netze mit Sortierung und Filter nach Status.
 */
@Named
@ViewScoped
public class NetzListeController implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private GeisternetzDao netzDao;

    private List<Geisternetz> netze;
    private List<Geisternetz> gefilterteNetze;

    @PostConstruct
    public void laden() {
        netze = netzDao.alle();
    }

    public List<Geisternetz> getNetze() { return netze; }

    public List<Geisternetz> getGefilterteNetze() { return gefilterteNetze; }
    public void setGefilterteNetze(List<Geisternetz> gefilterteNetze) { this.gefilterteNetze = gefilterteNetze; }

    public NetzStatus[] getAlleStatus() {
        return NetzStatus.values();
    }
}
