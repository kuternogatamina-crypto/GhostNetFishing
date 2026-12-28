package de.sheasepherd.ghostnet.controller;

import java.util.List;

import de.sheasepherd.ghostnet.dao.GeisternetzDao;
import de.sheasepherd.ghostnet.model.Geisternetz;
import de.sheasepherd.ghostnet.model.NetzStatus;
import jakarta.annotation.PostConstruct;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

/** Liste aller Netze. */
@Named
@ViewScoped
public class NetzListeController implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private GeisternetzDao netzDao;

    private List<Geisternetz> netze;
    private List<Geisternetz> gefilterteNetze;
    private String statusFilter;

    // Status aus der Adresse, z. B. von den Kacheln der Startseite
    @PostConstruct
    public void laden() {
        netze = netzDao.alle();
        String status = FacesContext.getCurrentInstance().getExternalContext()
                .getRequestParameterMap().get("status");
        for (NetzStatus s : NetzStatus.values()) {
            if (s.name().equals(status)) {
                statusFilter = s.getBezeichnung();
            }
        }
    }

    public List<Geisternetz> getNetze() { return netze; }

    public List<Geisternetz> getGefilterteNetze() { return gefilterteNetze; }
    public void setGefilterteNetze(List<Geisternetz> gefilterteNetze) { this.gefilterteNetze = gefilterteNetze; }

    public String getStatusFilter() { return statusFilter; }
    public void setStatusFilter(String statusFilter) { this.statusFilter = statusFilter; }

    public NetzStatus[] getAlleStatus() {
        return NetzStatus.values();
    }
}
