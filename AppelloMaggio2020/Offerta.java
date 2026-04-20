package it.unical.dimes.reti.usermade.AppelloMaggio2020;

import java.io.Serializable;
import java.util.Calendar;

public class Offerta implements Serializable {
    private Prodotto prod;
    private int offerta;
    private Client client;

    public Offerta(Prodotto prod, int offerta) {
        this.prod = prod;
        this.offerta = offerta;

    }
    public Prodotto getProd() {
        return prod;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public int getOfferta() {
        return offerta;
    }

    public Client getClient() {
        return client;
    }
}
