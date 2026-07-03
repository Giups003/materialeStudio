package appello_17_03_2024;
import java.net.*;
import java.io.*;
import java.util.*;


public class Sensore {

    private static final int portaStati = 3000;
    private static final int portaNotifiche = 4000;

    private static final String hostname = "localhost";

    private int id;

    public Sensore() {
        Random random = new Random();
        id = random.nextInt(1001); // Genera un identificativo casuale per il sensore
    }

    /**
     * Genera un nuovo stato del sensore con valori casuali per temperatura e umidità.
     * @return Un oggetto StatoSensore con dati generati.
     */
    private StatoSensore generaStato() {
        Random random = new Random();
        double temperatura = 15 + (35 - 15) * random.nextDouble(); // Temperatura tra 15°C e 35°C
        double umidita = 20 + (80 - 20) * random.nextDouble(); // Umidità tra 20% e 80%
        return new StatoSensore(id, temperatura, umidita);
    }

    /**
     * Invio periodico degli stati al server sulla porta 3000.
     */
    public void inviaStati() {
        Thread t = new Thread(() -> {
            try {
                InetAddress addr = InetAddress.getByName(hostname);
                Socket s = new Socket(addr, portaStati);
                while (true) {

                    ObjectOutputStream oos = new ObjectOutputStream(s.getOutputStream());

                    // Genera un nuovo stato
                    StatoSensore stato = generaStato();

                    // Invio dello stato al server
                    oos.writeObject(stato);
                    oos.flush();

                    // Legge la risposta del server
                    BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()));
                    String risposta = br.readLine();
                    System.out.println("Risposta del server: " + risposta);

                    // Chiude le connessioni
                    oos.close();
                    br.close();
                    s.close();

                    // Attesa prima dell'invio successivo
                    Thread.sleep(5000); // Invia uno stato ogni 5 secondi
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        t.start();
    }

    /**
     * Registra il sensore al server per ricevere notifiche.
     */
    public void registrati() throws Exception {
        InetAddress addr = InetAddress.getByName(hostname);
        Socket s = new Socket(addr, portaNotifiche);
        PrintWriter pw = new PrintWriter(s.getOutputStream(), true);
        pw.println(id); // Invio dell'ID del sensore
        pw.close();
        s.close();
    }

    /**
     * Ricezione delle notifiche dal server tramite UDP.
     */
    public void riceviNotifiche() throws Exception {
        DatagramSocket socket = new DatagramSocket(portaNotifiche);
        while (true) {
            byte[] buf = new byte[256];
            DatagramPacket packet = new DatagramPacket(buf, buf.length);
            socket.receive(packet);
            String msg = new String(packet.getData(), 0, packet.getLength());
            System.out.println("Notifica ricevuta: " + msg);
        }
    }

    public static void main(String[] args) throws Exception {
        Sensore s = new Sensore();

        // Avvia i thread per l'invio di stati e la ricezione di notifiche
        s.inviaStati();
        s.registrati();
        s.riceviNotifiche();
    }
}

