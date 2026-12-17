package Webtech.htw.demo.rest.model;

public class EintragDTO {

    private String name;
    private int menge;
    private String owner;   // E-Mail des Okta-Nutzers, kommt vom Frontend mit

    public EintragDTO() {}   // braucht Jackson zum Einlesen

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getMenge() { return menge; }
    public void setMenge(int menge) { this.menge = menge; }
    public String getOwner() { return owner; }
    public void setOwner(String owner) { this.owner = owner; }
}
