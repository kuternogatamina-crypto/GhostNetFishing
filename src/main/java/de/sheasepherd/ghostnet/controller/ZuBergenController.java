package de.sheasepherd.ghostnet.controller;

import java.io.Serializable;
import java.util.List;

import de.sheasepherd.ghostnet.dao.GeisternetzDao;
import de.sheasepherd.ghostnet.model.Geisternetz;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

/** Liste der Netze, die noch geborgen werden müssen. */
@Named
@ViewScoped
public class ZuBergenController implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private GeisternetzDao netzDao;

    private List<Geisternetz> netze;

    @PostConstruct
    public void laden() {
        netze = netzDao.offeneNetze();
    }

    public List<Geisternetz> getNetze() {
        return netze;
    }
}
