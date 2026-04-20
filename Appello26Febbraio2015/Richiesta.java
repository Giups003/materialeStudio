package it.unical.dimes.reti.usermade.Appello26Febbraio2015;

import java.io.Serializable;

public class Richiesta implements Serializable {
    private String hostname;
    private int port;
    private int A;
    private int B;

    public Richiesta(String hostname, int port, int A, int B){
        this.hostname=hostname;
        this.port=port;
        this.A=A;
        this.B=B;
    }

    public String getHostname() {
        return hostname;
    }

    public int getPort() {
        return port;
    }

    public int getA() {
        return A;
    }

    public int getB() {
        return B;
    }


}
