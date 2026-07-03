package appello_16_09_2024;

import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.TimeUnit;

public class Volo {

    private static int progr = 1;

    private int idVolo;
    private String aeroportoPartenza;
    private String aeroportoArrivo;
    private Calendar dataPartenza;
    private int postiTotali;
    private int postiOccupati;

    public Volo(String aeroportoPartenza, String aeroportoArrivo, Calendar dataPartenza, int postiTotali) {
        this.idVolo = progr;
        progr++;
        this.aeroportoPartenza = aeroportoPartenza;
        this.aeroportoArrivo = aeroportoArrivo;
        this.dataPartenza = dataPartenza;
        this.postiTotali = postiTotali;
        this.postiOccupati = 0;
    }

    public int getIdVolo() {
        return idVolo;
    }

    public int getPostiDisponibili() {
        return postiTotali-postiOccupati;
    }

    protected void aggiungiPrenotazione() {
        postiOccupati++;
    }

    protected void rimuoviPrenotazione() {
        postiOccupati--;
    }

    public boolean isPrenotabile() {
        long deadline = dataPartenza.getTimeInMillis() - TimeUnit.HOURS.toMillis(12);
        long now = Calendar.getInstance().getTimeInMillis();
        if(now >= deadline)
            return false;
        if(postiOccupati == postiTotali)
            return false;
        return true;
    }


}
