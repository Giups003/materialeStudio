package it.unical.dimes.reti.usermade.Appello12Luglio2022;

import java.io.Serializable;

public class Richiesta implements Serializable {

    private int idProd, numPezzi;

    public Richiesta(int idProd, int numPezzi) {
        this.idProd = idProd;
        this.numPezzi = numPezzi;
    }

    public int getIdProd() {
        return idProd;
    }

    public int getNumPezzi() {
        return numPezzi;
    }

    public String toString() {
        return "Prod: " + idProd + ", Pezzi: " + numPezzi;
    }
}
