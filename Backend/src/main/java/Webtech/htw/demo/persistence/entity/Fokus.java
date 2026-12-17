package Webtech.htw.demo.persistence.entity;

import jakarta.persistence.*;

@Entity
public class Fokus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String text;
    private boolean erledigt = false;
    private String owner;   // E-Mail des Okta-Nutzers, dem das To-Do gehört

    public Fokus() {}

    public Fokus(String text, String owner) {
        this.text = text;
        this.owner = owner;
    }

    public Long getId() { return id; }

    public String getText() { return text; }

    public void setText(String text) { this.text = text; }

    public boolean isErledigt() { return erledigt; }

    public void setErledigt(boolean erledigt) { this.erledigt = erledigt; }

    public String getOwner() { return owner; }
}
