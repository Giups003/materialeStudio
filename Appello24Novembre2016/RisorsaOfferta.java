package it.unical.dimes.reti.usermade.Appello24Novembre2016;

import java.io.Serializable;

public class RisorsaOfferta implements Serializable {
    private String nome, tipo, descrizione;

    public RisorsaOfferta(String nome, String tipo, String descrizione) {
        this.nome = nome;
        this.tipo = tipo;
        this.descrizione = descrizione;
    }

    public String getNome() {
        return nome;
    }

    public String getTipo() {
        return tipo;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public String toString(){
        return "Offerta per la risorsa: " + nome + ", di tipo " + tipo + ", con descrizione " + descrizione;
    }
}
