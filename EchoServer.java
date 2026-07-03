package appello_18_03_2021;
import java.io.*;
import java.net.*;

public class Client {
    private String serverHost;
    private int serverPort;

    public Client(String serverHost, int serverPort) {
        this.serverHost = serverHost;
        this.serverPort = serverPort;
    }

    public void inviaRichiesta(String idProdotto, int quantita, double prezzoMassimo) {
        try (Socket socket = new Socket(serverHost, serverPort);
             BufferedReader br = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter pw = new PrintWriter(socket.getOutputStream(), true)) {

            // Costruzione e invio della richiesta al server
            String richiesta = idProdotto + ", " + quantita + ", " + prezzoMassimo;
            System.out.println("Invio richiesta al server: " + richiesta);
            pw.println(richiesta);

            // Ricezione della risposta dal server
            String risposta = br.readLine();
            if (risposta == null || risposta.isEmpty() || risposta.equals("Nessuna offerta e' arrivata")) {
                System.out.println("Risposta dal server: Nessuna offerta disponibile.");
            } else {
                System.out.println("Risposta dal server: " + risposta);
            }
        } catch (IOException e) {
            System.err.println("Errore nella comunicazione con il server: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        // Configurazione del Client
        String serverHost = "localhost"; // Nome del server
        int serverPort = 1111;              // Porta del server

        Client client = new Client(serverHost, serverPort);

        // Parametri della richiesta
        String idProdotto = "Smartphone XYZ";
        int quantita = 2;
        double prezzoMassimo = 140.0;

        // Invio della richiesta
        client.inviaRichiesta(idProdotto, quantita, prezzoMassimo);
    }
}

