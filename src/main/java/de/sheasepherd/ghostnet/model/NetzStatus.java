package de.sheasepherd.ghostnet.model;

/** Status eines Geisternetzes. */
public enum NetzStatus {

    GEMELDET("Gemeldet", "warning"),
    BERGUNG_BEVORSTEHEND("Bergung bevorstehend", "info"),
    GEBORGEN("Geborgen", "success"),
    VERSCHOLLEN("Verschollen", "danger");

    private final String bezeichnung;
    // Farbe des Status-Schilds in PrimeFaces
    private final String farbe;

    NetzStatus(String bezeichnung, String farbe) {
        this.bezeichnung = bezeichnung;
        this.farbe = farbe;
    }

    public String getBezeichnung() {
        return bezeichnung;
    }

    public String getFarbe() {
        return farbe;
    }
}
