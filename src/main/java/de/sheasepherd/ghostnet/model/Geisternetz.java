package de.sheasepherd.ghostnet.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Version;

/** Gemeldetes Geisternetz. */
@Entity
public class Geisternetz {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Double breitengrad;

    @Column(nullable = false)
    private Double laengengrad;

    @Column(nullable = false)
    private Integer geschaetzteGroesse;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private NetzStatus status = NetzStatus.GEMELDET;

    @Column(nullable = false)
    private LocalDateTime gemeldetAm;

    @ManyToOne
    private Person meldendePerson;

    @ManyToOne
    private Person bergendePerson;

    @ManyToOne
    private Person verschollenGemeldetVon;

    @Version
    private Long version;

    @PrePersist
    void vorDemSpeichern() {
        if (gemeldetAm == null) {
            gemeldetAm = LocalDateTime.now();
        }
        if (status == null) {
            status = NetzStatus.GEMELDET;
        }
    }

    public boolean isAnonym() {
        return meldendePerson == null;
    }

    public Long getId() { return id; }

    public Double getBreitengrad() { return breitengrad; }
    public void setBreitengrad(Double breitengrad) { this.breitengrad = breitengrad; }

    public Double getLaengengrad() { return laengengrad; }
    public void setLaengengrad(Double laengengrad) { this.laengengrad = laengengrad; }

    public Integer getGeschaetzteGroesse() { return geschaetzteGroesse; }
    public void setGeschaetzteGroesse(Integer geschaetzteGroesse) { this.geschaetzteGroesse = geschaetzteGroesse; }

    public NetzStatus getStatus() { return status; }
    public void setStatus(NetzStatus status) { this.status = status; }

    public LocalDateTime getGemeldetAm() { return gemeldetAm; }

    public Person getMeldendePerson() { return meldendePerson; }
    public void setMeldendePerson(Person meldendePerson) { this.meldendePerson = meldendePerson; }

    public Person getBergendePerson() { return bergendePerson; }
    public void setBergendePerson(Person bergendePerson) { this.bergendePerson = bergendePerson; }

    public Person getVerschollenGemeldetVon() { return verschollenGemeldetVon; }
    public void setVerschollenGemeldetVon(Person verschollenGemeldetVon) { this.verschollenGemeldetVon = verschollenGemeldetVon; }

    public Long getVersion() { return version; }
}
