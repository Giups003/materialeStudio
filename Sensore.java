package appello_08_02_2023;

import java.io.Serializable;

public class Partecipazione implements Serializable {

    private int idConcorso;
    private String nome;
    private String cognome;
    private String cf;
    private String curriculum;


    public Partecipazione(int idConcorso, String nome, String cognome, String cf, String curriculum) {
        this.idConcorso = idConcorso;
        this.nome = nome;
        this.cognome = cognome;
        this.cf = cf;
        this.curriculum = curriculum;
    }

    public int getIdConcorso() {
        return idConcorso;
    }

    public String getNome() {
        return nome;
    }

    public String getCognome() {
        return cognome;
    }

    public String getCf() {
        return cf;
    }

    public String getCurriculum() {
        return curriculum;
    }
}
