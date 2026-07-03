package appello_14_06_2022;

import java.io.Serializable;

public class Offerta implements Serializable {

    private String settoreLavorativo;
    private String ruolo;
    private String tipo;
    private double RAL;

    private String pIvaAzienda;

    private int id;

    public Offerta(String settoreLavorativo, String ruolo, String tipo, double RAL, String pIvaAzienda) {
        this.settoreLavorativo = settoreLavorativo;
        this.ruolo = ruolo;
        this.tipo = tipo;
        this.RAL = RAL;
        this.pIvaAzienda = pIvaAzienda;
    }

    public String getSettoreLavorativo() {
        return settoreLavorativo;
    }

    public String getRuolo() {
        return ruolo;
    }

    public String getTipo() {
        return tipo;
    }

    public double getRAL() {
        return RAL;
    }

    public String getpIvaAzienda() {
        return pIvaAzienda;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }
}
