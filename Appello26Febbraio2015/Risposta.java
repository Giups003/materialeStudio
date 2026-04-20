package it.unical.dimes.reti.usermade.Appello26Febbraio2015;

import java.io.Serializable;

public class Risposta implements Serializable {
    private int C;

    public Risposta(int C) {
        this.C = C;
    }

    public int getC() {
        return C;
    }
}
