package it.unical.dimes.reti.usermade.Appello19Giugno2023;

import java.io.Serializable;
import java.util.LinkedList;
import java.util.List;

public class Sondaggio implements Serializable {
    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public LinkedList<String> getDomande() {
        return domande;
    }

    private int id;
    private String nome;
    private LinkedList<String> domande;

    public Sondaggio(int id, String nome, LinkedList<String> domande) {
        this.id = id;
        this.nome = nome;
        this.domande = domande;
    }
}
