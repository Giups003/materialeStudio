package appello_16_09_2024;

import java.io.Serializable;

public class Cancellazione implements Serializable {

    private int idPrenotazione;
    private String motivo;

    public Cancellazione(int idPrenotazione, String motivo) {
        this.idPrenotazione = idPrenotazione;
        this.motivo = motivo;
    }

    public int getIdPrenotazione() {
        return idPrenotazione;
    }

    public String getMotivo() {
        return motivo;
    }
}
