package appello_11_07_2023;

import java.io.ObjectOutputStream;
import java.net.*;
import java.util.Scanner;

public class Negozio {

    private static final int SERVER_PORT = 3000;
    private static final String MULTICAST_ADDRESS = "230.0.0.1";
    private static final int MULTICAST_PORT = 5000;

    public static void main(String[] args) {
        try {
            Scanner scanner = new Scanner(System.in);

            // Inserimento dettagli dell'offerta
            System.out.println("Inserisci Partita IVA:");
            String pIva = scanner.nextLine();

            System.out.println("Inserisci Nazione (es. IT, FR):");
            String nazione = scanner.nextLine();

            System.out.println("Inserisci Codice Prodotto:");
            String prodotto = scanner.nextLine();

            System.out.println("Inserisci Prezzo:");
            double prezzo = scanner.nextDouble();

            System.out.println("Inserisci Quantità:");
            int quantita = scanner.nextInt();

            Offerta offerta = new Offerta(pIva, nazione, prodotto, prezzo, quantita);

            // Invio dell'offerta al server
            try (Socket socket = new Socket("localhost", SERVER_PORT);
                 ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream())) {

                oos.writeObject(offerta);
                oos.flush();
                System.out.println("Offerta inviata al server.");
            }

            // Ascolto notifiche multicast
            MulticastSocket multicastSocket = new MulticastSocket(MULTICAST_PORT);
            multicastSocket.joinGroup(InetAddress.getByName(MULTICAST_ADDRESS));
            System.out.println("In ascolto per notifiche sul gruppo multicast...");

            byte[] buffer = new byte[1024];
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);

            while (true) {
                multicastSocket.receive(packet);
                String message = new String(packet.getData(), 0, packet.getLength());
                System.out.println("Ricevuto messaggio multicast: " + message);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

