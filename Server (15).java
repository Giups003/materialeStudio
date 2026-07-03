package appello_11_07_2023;

import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Cliente {

    private static final int SERVER_PORT = 4000;
    private static final int NOTIFICATION_PORT = 6000;

    public static void main(String[] args) {
        try {
            Scanner scanner = new Scanner(System.in);

            // Inserimento dettagli della richiesta
            System.out.println("Inserisci Codice Prodotto:");
            String prodotto = scanner.nextLine();

            System.out.println("Inserisci Nazione (es. IT, FR):");
            String nazione = scanner.nextLine();

            System.out.println("Vuoi ricevere notifiche per questo prodotto? (true/false):");
            boolean notifiche = scanner.nextBoolean();

            String richiesta = prodotto + "-" + nazione + "-" + notifiche;

            // Invio richiesta al server
            try (Socket socket = new Socket("localhost", SERVER_PORT);
                 BufferedReader br = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                 PrintWriter pw = new PrintWriter(socket.getOutputStream(), true);
                 ObjectInputStream ois = new ObjectInputStream(socket.getInputStream())) {

                pw.println(richiesta);

                // Ricezione della migliore offerta
                Object risposta = ois.readObject();
                if (risposta instanceof Offerta) {
                    Offerta offerta = (Offerta) risposta;
                    System.out.println("Migliore offerta ricevuta: ");
                    System.out.println(offerta);
                } else {
                    System.out.println("Nessuna offerta disponibile per il prodotto specificato.");
                }
            }

            // Ascolto notifiche UDP, se richiesto
            if (notifiche) {
                DatagramSocket socket = new DatagramSocket(NOTIFICATION_PORT);
                byte[] buffer = new byte[1024];
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);

                System.out.println("In ascolto per notifiche sul prodotto...");
                while (true) {
                    socket.receive(packet);
                    String message = new String(packet.getData(), 0, packet.getLength());
                    System.out.println("Ricevuta notifica: " + message);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

