package appello_11_07_2023;

import java.io.Serializable;

public class Offerta implements Serializable {

    private String pIva;
    private String nazione;
    private String prodotto;
    private double prezzo;
    private int quantita;

    public Offerta(String pIva, String nazione, String prodotto, double prezzo, int quantita) {
        this.pIva = pIva;
        this.nazione = nazione;
        this.prodotto = prodotto;
        this.prezzo = prezzo;
        this.quantita = quantita;
    }

    public String getpIva() {
        return pIva;
    }

    public String getNazione() {
        return nazione;
    }

    public String getProdotto() {
        return prodotto;
    }

    public double getPrezzo() {
        return prezzo;
    }

    public int getQuantita() {
        return quantita;
    }

    @Override
    public String toString() {
        return "Codice Prodotto: "+prodotto+"\nPrezzo: "+prezzo+"\nPartita IVA: "+pIva+"\nNazione: "+nazione;
    }

    @Override
    public boolean equals(Object o) {
        if(!(o instanceof Offerta))
            return false;
        Offerta offerta = (Offerta)o;
        return this.pIva.equals(offerta.pIva) && this.nazione.equals(offerta.nazione) && this.prodotto.equals(offerta.prodotto);
    }
}
