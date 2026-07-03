package appello_08_11_2024;

import java.io.Serializable;

public class Risposta implements Serializable {

    private double importoConvertito, tassoCambio;

    public Risposta(double importoConvertito, double tassoCambio) {
        this.importoConvertito = importoConvertito;
        this.tassoCambio = tassoCambio;
    }

    @Override
    public String toString() {
        return "Importo convertito: "+this.importoConvertito+"\nTasso di cambio: "+this.tassoCambio;
    }
}
