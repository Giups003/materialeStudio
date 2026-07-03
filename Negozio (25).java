package appello_15_01_2020;

import java.io.*;
import java.net.*;
import java.util.List;

public class Cliente {

    private static final String HOST_GESTORE = "localhost";
    private static final int PORTA_GESTORE = 1111;

    private String data;
    private int numeroPersone;

    public Cliente(String data, int numeroPersone) {
        this.data = data;
        this.numeroPersone = numeroPersone;
    }

    public void inviaRichiesta() {
        try (Socket socket = new Socket(HOST_GESTORE, PORTA_GESTORE)) {
            // Invio della richiesta al Gestore
            PrintWriter pw = new PrintWriter(socket.getOutputStream(), true);
            String richiesta = data + "," + numeroPersone;
            pw.println(richiesta);

            // Ricezione delle offerte dal Gestore
            ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());
            @SuppressWarnings("unchecked")
            List<String> offerte = (List<String>) ois.readObject();

            // Visualizzazione delle offerte ricevute
            if (offerte.isEmpty()) {
                System.out.println("Nessuna offerta ricevuta per la richiesta: " + richiesta);
            } else {
                System.out.println("Offerte ricevute per la richiesta: " + richiesta);
                for (String offerta : offerte) {
                    System.out.println(offerta);
                }
            }

        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        // Creazione di un cliente con dati di esempio
        Cliente cliente = new Cliente("2023-12-01", 2); // Data e numero persone
        cliente.inviaRichiesta();
    }
}

