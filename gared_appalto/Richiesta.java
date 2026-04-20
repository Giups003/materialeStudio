package it.unical.dimes.reti.usermade.gared_appalto;

import java.io.Serializable;

public class Richiesta implements Serializable {

    private String descrizione;
    private int imp_max;

    public Richiesta(String des, int imp_max) {
        this.descrizione = des;
        this.imp_max = imp_max;
    }

    public int getImp_max() {
        return imp_max;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public String toString(){
        return "Per l'opera "+descrizione+ " l'importo massimo è "+imp_max+".";
    }
}
