package de.sheasepherd.ghostnet.controller;

import de.sheasepherd.ghostnet.dao.GeisternetzDao;
import de.sheasepherd.ghostnet.model.NetzStatus;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

/**
 * Liefert die Zahlen fuer die Uebersicht auf der Startseite.
 */
@Named
@RequestScoped
public class StartController {

    @Inject
    private GeisternetzDao netzDao;

    public long getAnzahlGemeldet() {
        return netzDao.anzahl(NetzStatus.GEMELDET);
    }

    public long getAnzahlBergungBevorstehend() {
        return netzDao.anzahl(NetzStatus.BERGUNG_BEVORSTEHEND);
    }

    public long getAnzahlGeborgen() {
        return netzDao.anzahl(NetzStatus.GEBORGEN);
    }

    public long getAnzahlVerschollen() {
        return netzDao.anzahl(NetzStatus.VERSCHOLLEN);
    }
}
