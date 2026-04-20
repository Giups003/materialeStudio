package it.unical.dimes.reti.usermade.Appello04Settembre2019;

import java.io.Serializable;

public class Medico implements Serializable {
    private int mat;

    public Medico(int mat) {
        this.mat = mat;
    }

    public int getMat() {
        return mat;
    }
}
