package appello_04_09_2019;

import java.io.*;
import java.net.*;
import java.util.*;

public class Direzione {
    public static void main(String[] args) {
        try {
            DatagramSocket socket = new DatagramSocket(5000);
            byte[] buffer = new byte[1024];

            System.out.println("Direzione in ascolto per le statistiche...");

            while (true) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);

                ByteArrayInputStream bis = new ByteArrayInputStream(packet.getData(), 0, packet.getLength());
                ObjectInputStream ois = new ObjectInputStream(bis);

                Statistica statistica = (Statistica) ois.readObject();
                System.out.println("Ricevuta statistica: " + statistica);

                ois.close();

                // Verifica opzionale per terminare (ad esempio, un segnale specifico)
                // break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
