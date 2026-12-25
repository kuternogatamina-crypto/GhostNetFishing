package de.sheasepherd.ghostnet.controller;

import java.io.Serializable;
import java.util.List;

import de.sheasepherd.ghostnet.dao.GeisternetzDao;
import de.sheasepherd.ghostnet.model.Geisternetz;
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

    public List<Geisternetz> getNetze() {
        return netze;
    }
}
