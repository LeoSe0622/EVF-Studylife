package Webtech.htw.demo.rest.model;

public class FokusDTO {

    private String text;
    private String owner;   // E-Mail des Okta-Nutzers, kommt vom Frontend mit

    public FokusDTO() {}   // braucht Jackson zum Einlesen

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public String getOwner() { return owner; }
    public void setOwner(String owner) { this.owner = owner; }
}
