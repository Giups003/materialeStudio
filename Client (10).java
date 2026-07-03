package appello_11_01_2023;

import java.io.Serializable;
import java.util.Calendar;

public class Misura implements Serializable {

    private int idSensore;
    private double valoreMisurato;
    private Calendar timestamp;

    public Misura(int idSensore, double valoreMisurato, Calendar timestamp) {
        this.idSensore = idSensore;
        this.valoreMisurato = valoreMisurato;
        this.timestamp = timestamp;
        timestamp.get(Calendar.YEAR);
    }

    public int getIdSensore() {
        return idSensore;

    }

    public double getValoreMisurato() {
        return valoreMisurato;
    }

    public Calendar getTimestamp() {
        return timestamp;
    }
}
