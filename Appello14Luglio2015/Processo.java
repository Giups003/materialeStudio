package it.unical.dimes.reti.usermade.Appello14Luglio2015;

import java.io.Serializable;
import java.util.List;

public class Processo implements Serializable {

    private List<String> operazioni;
    private int id;

    public Processo(List<String> operazioni, int id) {
        this.id=id;
        this.operazioni = operazioni;
    }

    public List<String> getOperazioni() {
        return operazioni;
    }

    public int getId() {
        return id;
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Processo con operazioni: ");
        for (String operazione : operazioni) {
            sb.append(operazione);
            sb.append(", ");
        }
        return sb.toString();
    }
}
