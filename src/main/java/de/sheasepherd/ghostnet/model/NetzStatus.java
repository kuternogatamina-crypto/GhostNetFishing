package de.sheasepherd.ghostnet.model;

/**
 * Die vier Zustaende, die ein Geisternetz durchlaufen kann
 * (siehe Zustandsdiagramm, Abb. 1).
 */
public enum NetzStatus {

    GEMELDET("Gemeldet"),
    BERGUNG_BEVORSTEHEND("Bergung bevorstehend"),
    GEBORGEN("Geborgen"),
    VERSCHOLLEN("Verschollen");

    private final String bezeichnung;

    NetzStatus(String bezeichnung) {
        this.bezeichnung = bezeichnung;
    }

    /** Lesbarer Name fuer die Oberflaeche. */
    public String getBezeichnung() {
        return bezeichnung;
    }
}
