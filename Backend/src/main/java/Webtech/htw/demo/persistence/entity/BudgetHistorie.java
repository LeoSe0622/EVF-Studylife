package Webtech.htw.demo.persistence.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

// Ein Eintrag pro Abzug vom Budget (z. B. nach einem Einkauf)
@Entity
public class BudgetHistorie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private double betrag;          // was abgezogen wurde
    private double restBudget;      // Budget nach dem Abzug
    private LocalDateTime datum;    // wann abgezogen wurde
    private String owner;           // E-Mail des Okta-Nutzers, dem der Eintrag gehört

    public BudgetHistorie() {
        // von JPA benötigt
    }

    public BudgetHistorie(double betrag, double restBudget, LocalDateTime datum, String owner) {
        this.betrag = betrag;
        this.restBudget = restBudget;
        this.datum = datum;
        this.owner = owner;
    }

    public Long getId() { return id; }

    public double getBetrag() { return betrag; }

    public double getRestBudget() { return restBudget; }

    public LocalDateTime getDatum() { return datum; }

    public String getOwner() { return owner; }
}