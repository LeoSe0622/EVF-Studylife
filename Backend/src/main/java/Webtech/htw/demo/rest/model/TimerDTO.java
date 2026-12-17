package Webtech.htw.demo.rest.model;

public class TimerDTO {

    private String name;
    private int minuten;
    private String owner;   // E-Mail des Okta-Nutzers, kommt vom Frontend mit

    public TimerDTO() {}   // braucht Jackson zum Einlesen

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getMinuten() { return minuten; }
    public void setMinuten(int minuten) { this.minuten = minuten; }
    public String getOwner() { return owner; }
    public void setOwner(String owner) { this.owner = owner; }
}
