package it.unical.dimes.reti.usermade.Appello30Gennaio2018;

import java.net.InetAddress;

public class Venditore {
    private static int port;
    private static InetAddress ip;

    public static InetAddress getIp() {
        return ip;
    }

    public static int getPort() {
        return port;
    }
}
