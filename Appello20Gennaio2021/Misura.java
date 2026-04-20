package it.unical.dimes.reti.usermade.Appello20Gennaio2021;

import java.io.Serializable;

public class Misura implements Serializable {
    private int id;
    private double valore;
    private long timestamp;

    public Misura(int id, double valore, long timestamp) {
        this.id = id;
        this.valore = valore;
        this.timestamp = timestamp;
    }

    public int getId() {
        return id;
    }
    public double getValore() {
        return valore;
    }
    public long getTimestamp() {
        return timestamp;
    }

    public String toString() {
        return "Misura del sensore "+id+" con valore "+valore+", nell'istante timestamp "+timestamp;
    }
}
