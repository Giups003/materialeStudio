package appello_15_01_2020;
import java.net.*;
import java.io.*;
import java.util.*;

public class CentroBenessere {

    private static final String gAddress = "224.3.2.1";
    private static final int gPort = 2222;

    private static final String gestore = "localhost";
    private static final int portaCentriBenessere = 3333;

    private String hostname;

    public CentroBenessere(String hostname) {
        this.hostname = hostname;
    }

    private String generaOfferta() {
        Random random = new Random();
        int prezzo = random.nextInt(101)+50;
        String offerta = hostname+","+prezzo;
        return offerta;
    }

    private void inviaOfferta(String offerta) throws Exception {
        InetAddress addr = InetAddress.getByName(gestore);
        Socket s = new Socket(addr, portaCentriBenessere);
        PrintWriter pw = new PrintWriter(s.getOutputStream(), true);
        pw.println(offerta);
        pw.close();
        s.close();
    }

    private boolean condizione() {
        Random random = new Random();
        double num = random.nextDouble();
        return num > 0.3;
    }

    public void avvia() throws Exception {
        InetAddress group = InetAddress.getByName(gAddress);
        MulticastSocket socket = new MulticastSocket(gPort);
        socket.joinGroup(group);
        while(true) {
            byte[] buf = new byte[128];
            DatagramPacket packet = new DatagramPacket(buf, buf.length);
            socket.receive(packet);
            String msg = new String(packet.getData(), 0, packet.getLength());
            System.out.println(msg);
            if(condizione()) {
                inviaOfferta(generaOfferta());
            }
        }

    }

    public static void main(String[] args) throws Exception {
        new CentroBenessere("localhost").avvia();
    }
}
