package appello_12_07_2022;

import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {
    private static final String GROUP_ADDRESS = "230.0.0.1";
    private static final int GROUP_PORT = 3000;
    private static final int RESI_PORT = 5000;

    public static void main(String[] args) {
        try {
            // Thread per ricevere offerte multicast
            new Thread(Client::riceviOfferte).start();

            // Ciclo interattivo per inviare richieste di acquisto o reso
            Scanner scanner = new Scanner(System.in);
            while (true) {
                System.out.println("\nScegli un'opzione:");
                System.out.println("1. Effettua una richiesta di acquisto");
                System.out.println("2. Effettua una richiesta di reso");
                System.out.println("3. Esci");

                int scelta = scanner.nextInt();
                scanner.nextLine(); // Consuma il newline

                if (scelta == 1) {
                    System.out.println("Inserisci l'ID del prodotto:");
                    String prodotto = scanner.nextLine();
                    System.out.println("Inserisci il numero di pezzi da acquistare:");
                    int pezzi = scanner.nextInt();

                    System.out.println("Inserisci la porta TCP dell'offerta:");
                    int portaOfferta = scanner.nextInt();
                    scanner.nextLine(); // Consuma il newline

                    effettuaAcquisto(prodotto, pezzi, portaOfferta);
                } else if (scelta == 2) {
                    System.out.println("Inserisci l'ID dell'ordine per il reso:");
                    int idOrdine = scanner.nextInt();
                    scanner.nextLine(); // Consuma il newline

                    effettuaReso(idOrdine);
                } else if (scelta == 3) {
                    System.out.println("Chiusura del client...");
                    break;
                } else {
                    System.out.println("Scelta non valida. Riprova.");
                }
            }
            scanner.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void riceviOfferte() {
        try (MulticastSocket socket = new MulticastSocket(GROUP_PORT)) {
            InetAddress group = InetAddress.getByName(GROUP_ADDRESS);
            socket.joinGroup(group);

            byte[] buffer = new byte[1024];
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);

            System.out.println("In ascolto di nuove offerte...");
            while (true) {
                socket.receive(packet);
                String messaggio = new String(packet.getData(), 0, packet.getLength());
                System.out.println("Offerta ricevuta:\n" + messaggio);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void effettuaAcquisto(String prodotto, int pezzi, int portaOfferta) {
        try (Socket socket = new Socket("localhost", portaOfferta);
             ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
             BufferedReader br = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            // Invia richiesta
            Richiesta richiesta = new Richiesta(prodotto, pezzi);
            oos.writeObject(richiesta);
            oos.flush();

            // Riceve risposta
            String risposta = br.readLine();
            String[] datiRisposta = risposta.split("#");
            int idOrdine = Integer.parseInt(datiRisposta[0]);
            double importoTotale = Double.parseDouble(datiRisposta[1]);

            System.out.println("Acquisto completato. ID ordine: " + idOrdine + ", Importo totale: €" + importoTotale);

        } catch (Exception e) {
            System.out.println("Errore durante l'acquisto: " + e.getMessage());
        }
    }

    private static void effettuaReso(int idOrdine) {
        try (Socket socket = new Socket("localhost", RESI_PORT);
             PrintWriter pw = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader br = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            // Invia richiesta di reso
            pw.println(idOrdine);

            // Riceve risposta
            double rimborso = Double.parseDouble(br.readLine());
            if (rimborso > 0) {
                System.out.println("Reso completato. Rimborso: €" + rimborso);
            } else {
                System.out.println("Reso non accettato. ID ordine non valido o scaduto.");
            }

        } catch (Exception e) {
            System.out.println("Errore durante il reso: " + e.getMessage());
        }
    }
}

