package it.unical.dimes.reti.usermade.Appello30Gennaio2018;

import java.io.Serializable;

public class Richiesta implements Serializable {
    private int idProd;
    private int quantity;

    public Richiesta(int idProd, int quantità) {
        this.idProd = idProd;
        this.quantity=quantità;
    }

    public int getIdProd() {
        return idProd;
    }
    public int getQuantity() {
        return quantity;
    }

    public String toString(){
        return "<"+idProd+","+quantity+">";
    }
}
