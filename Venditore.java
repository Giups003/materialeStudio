package appello_17_03_2024;

import java.io.Serializable;

public class StatoSensore implements Serializable {

    private int idSensore;
    private double temperaturaAria;
    private double umiditaSuolo;

    private int progressivo;

    public StatoSensore(int idSensore, double temperaturaAria, double umiditaSuolo) {
        this.idSensore = idSensore;
        this.temperaturaAria = temperaturaAria;
        this.umiditaSuolo = umiditaSuolo;
    }

    public int getIdSensore() {
        return idSensore;
    }

    public double getTemperaturaAria() {
        return temperaturaAria;
    }

    public double getUmiditaSuolo() {
        return umiditaSuolo;
    }

    public int getProgressivo() {
        return progressivo;
    }

    public void setProgressivo(int progressivo) {
        this.progressivo = progressivo;
    }

    @Override
    public String toString() {
        return idSensore+"#"+progressivo+"#"+temperaturaAria+"#"+umiditaSuolo;
    }

}
