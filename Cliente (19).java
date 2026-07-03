package appello_11_11_2022;

import java.io.Serializable;

public class Risposta implements Serializable {

    private double X, Y;

    public Risposta(double X, double Y) {
        this.X=X;
        this.Y=Y;
    }

    @Override
    public String toString() {
        return "<"+X+"; "+Y+">";
    }
}
