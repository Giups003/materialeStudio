package it.unical.dimes.reti.usermade.Appello11Luglio2023;

import java.io.Serializable;

public class Richiesta implements Serializable {
    private String piva;

    public String getNazione() {
        return nazione;
    }

    public int getCodProd() {
        return codProd;
    }

    public int getPrezzo() {
        return prezzo;
    }

    public int getQta() {
        return qta;
    }

    private String nazione;
    private int codProd;

    public void setPrezzo(int prezzo) {
        this.prezzo = prezzo;
    }

    public void setNazione(String nazione) {
        this.nazione = nazione;
    }

    public void setPiva(String piva) {
        this.piva = piva;
    }

    public void setCodProd(int codProd) {
        this.codProd = codProd;
    }

    public void setQta(int qta) {
        this.qta = qta;
    }

    private int prezzo;
    private int qta;

    public Richiesta(String piva,String nazione,int codProd,int prezzo,int qta) {
        this.piva = piva;
        this.nazione = nazione;
        this.codProd = codProd;
        this.prezzo = prezzo;
        this.qta = qta;
    }

    public String getPiva() {
        return piva;
    }






}
