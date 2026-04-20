package it.unical.dimes.reti.usermade.Appello30Gennaio2018;

import java.io.Serializable;

public class Risposta implements Serializable {

    private int idProd;
    private int qta;
    private int prezzo;
    private int idIntermediario;

    public int getIdProd() {
        return idProd;
    }
    public int getQta() {
        return qta;
    }

    public int getIdIntermediario() {
        return idIntermediario;
    }

    public int getPrezzo() {
        return prezzo;
    }

    public Risposta(int idProd, int qta, int prezzo, int idIntermediario) {
        this.idProd = idProd;
        this.qta = qta;
        this.prezzo = prezzo;
        this.idIntermediario = idIntermediario;
    }

    public String toString(){
        return idProd+","+qta+","+prezzo+","+idIntermediario;
    }
}
