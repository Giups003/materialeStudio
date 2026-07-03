package appello_16_09_2024;

import java.io.Serializable;

public class Prenotazione implements Serializable {

    private int idPrenotazione;
    private int idVolo;
    private String idPassegero;
    private String nome;
    private String cognome;
    private int numPosto;
    private String tipoPassegero;

    public Prenotazione(int idVolo, String idPassegero, String nome, String cognome, int numPosto, String tipoPassegero) {
        this.idVolo = idVolo;
        this.idPassegero = idPassegero;
        this.nome = nome;
        this.cognome = cognome;
        this.numPosto = numPosto;
        this.tipoPassegero = tipoPassegero;
    }

    public int getIdPrenotazione() {
        return idPrenotazione;
    }

    public int getIdVolo() {
        return idVolo;
    }

    public String getIdPassegero() {
        return idPassegero;
    }

    public String getNome() {
        return nome;
    }

    public String getCognome() {
        return cognome;
    }

    public int getNumPosto() {
        return numPosto;
    }

    public String getTipoPassegero() {
        return tipoPassegero;
    }

    public void setIdPrenotazione(int idPrenotazione) {
        this.idPrenotazione = idPrenotazione;
    }
}
