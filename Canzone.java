package appello_05_2020;

import java.io.Serializable;
import java.net.InetAddress;

public class Offerta implements Serializable {

    private String codiceProdotto;
    private InetAddress cliente;
    private int cifraOfferta;

    public Offerta(String codiceProdotto, InetAddress cliente, int cifraOfferta) {
        this.codiceProdotto = codiceProdotto;
        this.cliente = cliente;
        this.cifraOfferta = cifraOfferta;
    }

    public String getCodiceProdotto() {
        return codiceProdotto;
    }

    public InetAddress getCliente() {
        return cliente;
    }

    public int getCifraOfferta() {
        return cifraOfferta;
    }
}
