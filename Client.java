package appello_05_2020;

import java.io.Serializable;
import java.util.Calendar;

public class Prodotto {

    private String codice;
    private Calendar deadline;
    private int prezzoMinimo;

    public Prodotto(String codice, Calendar deadline, int prezzoMinimo) {
        this.codice = codice;
        this.deadline = deadline;
        this.prezzoMinimo = prezzoMinimo;
    }

    public String getCodice() {
        return codice;
    }

    public Calendar getDeadline() {
        return deadline;
    }

    public int getPrezzoMinimo() {
        return prezzoMinimo;
    }
}
