package it.unical.dimes.reti.usermade.Appello24Novembre2016;

import java.io.Serializable;

public class RisorsaRichiesta  implements Serializable {
    private String tipo, descrizione;

    public RisorsaRichiesta(String tipo, String descrizione) {
        this.tipo = tipo;
        this.descrizione = descrizione;
    }

    public String getTipo() {
        return tipo;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public String toString(){
        return "Richiesta per la risorsa di tipo " + tipo + ", con descrizione " + descrizione;
    }
}
