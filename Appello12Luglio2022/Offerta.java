package it.unical.dimes.reti.usermade.Appello12Luglio2022;

import java.io.Serializable;
import java.util.Calendar;

public class Offerta implements Serializable {
    private int idProd, numPezzi;
    private double prezzoScontato;
    private boolean status=false;
    private Calendar time;

    public Offerta(int idProd, int numPezzi, double prezzoScontato, Calendar instance) {
        this.idProd = idProd;
        this.time=instance;
        this.numPezzi = numPezzi;
        this.prezzoScontato = prezzoScontato;
    }

    public int getIdProd() {
        return idProd;
    }


    public void setNumPezzi(int numPezzi) {
        this.numPezzi = numPezzi;
    }
    public Calendar getTime(){
        return time;
    }

    public int getNumPezzi() {
        return numPezzi;
    }

    public double getPrezzoScontato() {
        return prezzoScontato;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public boolean getStatus() {
        return status;
    }
}
