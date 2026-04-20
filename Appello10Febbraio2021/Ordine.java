package it.unical.dimes.reti.usermade.Appello10Febbraio2021;

import java.io.Serializable;

public class Ordine implements Serializable {
    private int idAgente, qta, idProd;

    public Ordine(int idAgente, int qta, int idProd) {
        this.idAgente = idAgente;
        this.qta = qta;
        this.idProd = idProd;
    }

    public int getIdAgente() {
        return idAgente;
    }

    public void setIdAgente(int idAgente) {
        this.idAgente = idAgente;
    }

    public int getQta() {
        return qta;
    }

    public void setQta(int qta) {
        this.qta = qta;
    }

    public int getIdProd() {
        return idProd;
    }

    public String toString(){
        return "Id agente: " + idAgente + ", qta: " + qta + ", idProd: " + idProd;
    }

}
