package Webtech.htw.demo.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

// Neuer Tabellenname, weil sich der Primary Key von Long (user_id) zu String (owner) geändert hat.
// ddl-auto: update kann einen bestehenden Primary Key nicht ändern, legt aber neue Tabellen automatisch an.
// Die alte Tabelle "budget" wird nicht mehr benutzt.
@Table(name = "budget_pro_nutzer")
@Entity
public class Budget {

    // Jeder User hat genau ein Budget -> seine E-Mail (owner) von Okta ist gleichzeitig der Primary Key
    @Id
    private String owner;

    // BigDecimal statt double: keine Rundungsfehler bei Geldbeträgen
    private double amount = 0.0;

    public Budget() {
        // von JPA benötigt
    }

    public Budget(String owner) {
        this.owner = owner;
    }

    public String getOwner() {
        return owner;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }
}

