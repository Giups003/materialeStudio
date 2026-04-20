package it.unical.dimes.reti.usermade.Appello04Settembre2019;

import java.io.Serializable;

public class Statistica implements Serializable {
    private int idEsame;
    private int numPazientiPren;
    private int numPazientiCoda;

    public Statistica(int idEsame, int numPazientiPren, int numPazientiCoda) {
        this.idEsame = idEsame;
        this.numPazientiPren = numPazientiPren;
        this.numPazientiCoda = numPazientiCoda;
    }

    public String toString(){
        return "id esame: "+idEsame+"; numero di pazienti prenotati: "+numPazientiPren+"; numero pazienti in coda: "+numPazientiCoda;
    }
}

