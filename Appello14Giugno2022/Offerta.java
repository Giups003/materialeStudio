package it.unical.dimes.reti.usermade.Appello14Giugno2022;

import java.io.Serializable;

public class Offerta implements Serializable {
    private String settore, ruolo, tipo;
    private int RAL;

    public Offerta(String settore, String ruolo, String tipo, int RAL){
        this.settore= settore;
        this.ruolo=ruolo;
        this.tipo=tipo;
        this.RAL=RAL;
    }

    public String getSettore() {
        return settore;
    }

    public void setSettore(String settore) {
        this.settore = settore;
    }

    public String getRuolo() {
        return ruolo;
    }

    public void setRuolo(String ruolo) {
        this.ruolo = ruolo;
    }

    public String getTipo() {
        return tipo;
    }
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }
    public int getRAL() {
        return RAL;
    }
    public void setRAL(int RAL) {
        this.RAL = RAL;
    }

    public String toString(){
        return "Offerta per il settore "+settore+", di tipo "+tipo+", per il ruolo "+ruolo+" con RAL "+RAL;
    }

}
