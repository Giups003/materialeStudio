package appello_12_07_2022;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class Offerta {

    private int porta;
    private String prodotto;
    private double prezzo;
    private double percentualeSconto;

    private AtomicInteger pezzi;
    private AtomicBoolean status;

    public Offerta(int porta, String prodotto, double prezzo, int pezzi, int sconto) {
        this.porta = porta;
        this.prodotto = prodotto;
        this.prezzo = prezzo;
        this.pezzi = new AtomicInteger(pezzi);
        percentualeSconto = ((double)sconto)/100;
        status = new AtomicBoolean(true);
    }

    public int getPorta() {
        return porta;
    }

    public String getProdotto() {
        return prodotto;
    }

    public double getPrezzo() {
        return prezzo;
    }

    public double getPercentualeSconto() {
        return percentualeSconto;
    }

    public int getPezzi() {
        return pezzi.get();
    }

    public boolean getStatus() {
        return status.get();
    }

    public void termina() {
        status.set(false);
    }

    public double getPrezzoScontato() {
        return prezzo - prezzo*percentualeSconto;
    }

    public int pezziVenduti(int pezziRichiesti) { //supposto >0
        int ret;
        synchronized(pezzi) {
            int pezziAttuali = pezzi.get();
            if(pezziRichiesti >= pezziAttuali)
                ret = pezziAttuali;
            else
                ret = pezziRichiesti;
            pezzi.set(pezziAttuali-ret);
        }
        return ret;
    }

    @Override
    public String toString() {
        return "Porta TCP: "+porta+"\nID Prodotto: "+prodotto+"\nPrezzo: "+prezzo+"Sconto: "+
                percentualeSconto*100+"%\nPezzi disponibili: "+pezzi;
    }
}
