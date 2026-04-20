package it.unical.dimes.reti.usermade.gared_appalto;

import java.io.Serializable;

public class Offerta implements Serializable {

    private int id_part;
    private int importo;

    public Offerta(int id_part, int importo) {
        this.id_part = id_part;
        this.importo = importo;
    }
    public int getId_part() {
        return id_part;
    }

    public int getImporto() {
        return importo;
    }

    public String toString(){
        return "Il partecipante "+id_part+" ha fatto un'offerta con importo "+importo;
    }

}
