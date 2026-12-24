package de.sheasepherd.ghostnet.util;

/** Fehler, wenn eine Aktion im aktuellen Status nicht erlaubt ist. */
public class AktionNichtMoeglichException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public AktionNichtMoeglichException(String meldung) {
        super(meldung);
    }
}
