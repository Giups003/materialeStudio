package appello_07_09_2022;

import java.io.*;
import java.net.*;
import java.util.*;

public class Utente {

    private static final String serverAddress = "localhost";
    private static final int portaPrenotazioni = 3000;
    private static final String gAddress = "230.0.0.1";
    private static final int gPort = 5000;
    private static final int portaConferme = 4000;

    public void inviaRichiesta(String categoria) {
        try (Socket socket = new Socket(serverAddress, portaPrenotazioni);
             PrintWriter pw = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader br = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            // Invio della categoria
            pw.println(categoria);

            // Ricezione della risposta
            String risposta = br.readLine();
            if (risposta.contains("-")) {
                String[] parts = risposta.split("-");
                int numeroPrenotazione = Integer.parseInt(parts[0]);
                String password = parts[1];
                System.out.println("Prenotazione accettata! Numero: " + numeroPrenotazione + ", Password: " + password);

                // Avvio del listener multicast per ricevere notifiche
                new ListenerMulticast(numeroPrenotazione, password).start();
            } else {
                System.out.println("Risposta dal server: " + risposta);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    class ListenerMulticast extends Thread {
        private int numeroPrenotazione;
        private String password;

        public ListenerMulticast(int numeroPrenotazione, String password) {
            this.numeroPrenotazione = numeroPrenotazione;
            this.password = password;
        }

        @Override
        public void run() {
            try (MulticastSocket socket = new MulticastSocket(gPort)) {
                socket.joinGroup(InetAddress.getByName(gAddress));

                byte[] buf = new byte[256];
                DatagramPacket packet = new DatagramPacket(buf, buf.length);

                while (true) {
                    socket.receive(packet);
                    String msg = new String(packet.getData(), 0, packet.getLength());
                    System.out.println("Messaggio multicast ricevuto: " + msg);

                    // Verifica se la prenotazione in lavorazione è la propria
                    if (msg.contains("numero " + numeroPrenotazione)) {
                        System.out.println("Invio della conferma al server...");

                        // Invio della password di conferma
                        try (Socket confermaSocket = new Socket(serverAddress, portaConferme);
                             PrintWriter pw = new PrintWriter(confermaSocket.getOutputStream(), true);
                             BufferedReader br = new BufferedReader(new InputStreamReader(confermaSocket.getInputStream()))) {

                            pw.println(password);

                            // Ricezione del link della conferenza
                            String link = br.readLine();
                            System.out.println("Link conferenza ricevuto: " + link);
                        } catch (SocketTimeoutException e) {
                            System.out.println("Timeout raggiunto, la prenotazione è stata annullata.");
                        }

                        break; // Fine del listener per questa prenotazione
                    }
                }

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args) {
        Utente utente = new Utente();
        Scanner scanner = new Scanner(System.in);

        System.out.println("Inserisci la categoria dell'operazione (fiscale, catasto, sociale, scuola): ");
        String categoria = scanner.nextLine();
        utente.inviaRichiesta(categoria);
    }
}

