package it.unical.dimes.reti.usermade.AppelloMaggio2020;

import java.io.Serializable;

public class Prodotto implements Serializable {
    private int ID;
    private int prezzoMin;
    private int scadenza;

    public Prodotto(int ID, int prezzoMin, int scadenza) {
        this.ID = ID;
        this.prezzoMin = prezzoMin;
        this.scadenza = scadenza;
    }
    public int getID() {
        return ID;
    }

    public int getPrezzoMin() {
        return prezzoMin;
    }

    public int getScadenza() {
        return scadenza;
    }
}
