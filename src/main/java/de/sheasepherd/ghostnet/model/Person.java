package de.sheasepherd.ghostnet.model;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Eine Person, die Netze meldet oder birgt.
 * Meldende Personen ohne Konto haben nur Name und Telefonnummer.
 * Benutzername und Passwort werden erst bei der Registrierung gesetzt.
 */
@Entity
public class Person implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 30)
    private String telefon;

    @Column(unique = true, length = 50)
    private String benutzername;

    /** Gesalzener Hash des Passworts, niemals das Passwort selbst. */
    @Column(length = 200)
    private String passwortHash;

    public Person() {
        // fuer JPA
    }

    public Person(String name, String telefon) {
        this.name = name;
        this.telefon = telefon;
    }

    public Long getId() { return id; }

    public boolean hatKonto() {
        return benutzername != null;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getTelefon() { return telefon; }
    public void setTelefon(String telefon) { this.telefon = telefon; }

    public String getBenutzername() { return benutzername; }
    public void setBenutzername(String benutzername) { this.benutzername = benutzername; }

    public String getPasswortHash() { return passwortHash; }
    public void setPasswortHash(String passwortHash) { this.passwortHash = passwortHash; }
}
