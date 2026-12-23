package de.sheasepherd.ghostnet.controller;

import java.io.Serializable;

import de.sheasepherd.ghostnet.dao.GeisternetzDao;
import de.sheasepherd.ghostnet.model.Geisternetz;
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

    private Long id;
    private Geisternetz netz;

    public void laden() {
        if (id != null) {
            netz = netzDao.finde(id);
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Geisternetz getNetz() { return netz; }
}
