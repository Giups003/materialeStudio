package it.unical.dimes.reti.usermade.Appello19Giugno2023;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class RispostaSondaggio implements Serializable {
    private LinkedList<String> risposte;

    public RispostaSondaggio() {
        risposte = new LinkedList<>();
    }

    public void setRisposte(LinkedList<String> risposte) {
        this.risposte = risposte;
    }

    public LinkedList<String> getRisposte() {
        return risposte;
    }
}
