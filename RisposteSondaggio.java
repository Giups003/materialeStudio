package appello_15_01_2025;

import java.io.Serializable;
import java.util.Calendar;

public class Partita implements Serializable {

    private String codice;
    private String squadraCasa;
    private String squadraOspite;
    private int goalCasa;
    private int goalOspite;
    private String dataOra;

    public Partita(String codice, String squadraCasa, String squadraOspite, int goalCasa, int goalOspite, String dataOra) {
        this.codice = codice;
        this.squadraCasa = squadraCasa;
        this.squadraOspite = squadraOspite;
        this.goalCasa = goalCasa;
        this.goalOspite = goalOspite;
        this.dataOra = dataOra;
    }

    public String getCodice() {
        return codice;
    }

    public String getSquadraCasa() {
        return squadraCasa;
    }

    public String getSquadraOspite() {
        return squadraOspite;
    }

    public int getGoalCasa() {
        return goalCasa;
    }

    public int getGoalOspite() {
        return goalOspite;
    }

    public String getDataOra() {
        return dataOra;
    }
}
