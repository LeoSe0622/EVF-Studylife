package Webtech.htw.demo.rest.model;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class BudgetDto {
        private double amount;
        private String owner;   // E-Mail des Okta-Nutzers, kommt vom Frontend mit

        public BudgetDto() {}   // braucht Jackson zum Einlesen

        public double getAmount() { return amount; }
        public void setAmount(double amount) { this.amount = amount; }
        public String getOwner() { return owner; }
        public void setOwner(String owner) { this.owner = owner; }
}
