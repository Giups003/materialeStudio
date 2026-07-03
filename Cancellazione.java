package appello_12_07_2022;

import java.io.Serializable;
import java.util.Calendar;

public class Richiesta implements Serializable {

    private String prodotto;
    private int pezzi;

    private Calendar timestamp;
    private int id;
    private double importoTotale;

    public Richiesta(String prodotto, int pezzi) {
        this.prodotto = prodotto;
        this.pezzi = pezzi;
    }

    public void setTimestamp() {
        this.timestamp = Calendar.getInstance();
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setImportoTotale(double importoTotale) {
        this.importoTotale = importoTotale;
    }

    public String getProdotto() {
        return prodotto;
    }

    public int getPezzi() {
        return pezzi;
    }

    public Calendar getTimestamp() {
        return timestamp;
    }

    public double getImportoTotale() {
        return importoTotale;
    }
}
