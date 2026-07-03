package appello_18_03_2021;

import java.io.Serializable;
import java.net.InetAddress;

public class Offerta implements Serializable {

    private String idNegozio;
    private String idProdotto;
    private double prezzoAcquisto;
    private int quantita;

    private InetAddress ipNegozio;

    public Offerta(String idNegozio, InetAddress ipNegozio, String idProdotto, int quantita, double prezzoAcquisto) {
        this.idNegozio = idNegozio;
        this.ipNegozio = ipNegozio;
        this.idProdotto = idProdotto;
        this.quantita = quantita;
        this.prezzoAcquisto = prezzoAcquisto;
    }


    public String getIdNegozio() {
        return idNegozio;
    }

    public InetAddress getIpNegozio() {
        return ipNegozio;
    }

    public String getIdProdotto() {
        return idProdotto;
    }

    public double getPrezzoAcquisto() {
        return prezzoAcquisto;
    }

    public int getQuantita() {
        return quantita;
    }

    public double getImportoVendita() {
        return quantita*prezzoAcquisto;
    }
}
