package appello_04_09_2019;

import java.io.Serializable;

public class Statistica implements Serializable {

    private String esame;
    private int pazientiPrenotati;
    private int pazientiCoda;


    public Statistica(String esame, int pazientiPrenotati, int pazientiCoda) {
        this.esame = esame;
        this.pazientiPrenotati = pazientiPrenotati;
        this.pazientiCoda = pazientiCoda;
    }

    public String getEsame() {
        return esame;
    }

    public int getPazientiPrenotati() {
        return pazientiPrenotati;
    }

    public int getPazientiCoda() {
        return pazientiCoda;
    }

    @Override
    public String toString() {
        return "Esame: " + esame + ", Pazienti prenotati: " + pazientiPrenotati + ", Pazienti in coda: " + pazientiCoda;
    }
}
