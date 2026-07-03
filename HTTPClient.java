package appello_18_03_2021;
import java.io.*;
import java.net.*;
import java.util.*;

public class Negozio {
    private String idNegozio;
    private int portaNegozi = 2222;
    private int portaNotifiche = 3333;
    private Map<String, Prodotto> inventario; // Mappa di prodotti disponibili

    public Negozio(String idNegozio) {
        this.idNegozio = idNegozio;
        this.inventario = Collections.synchronizedMap(new HashMap<>());
    }

    // Aggiunge un prodotto all'inventario
    public void aggiungiProdotto(String idProdotto, int quantita, double prezzo) {
        inventario.put(idProdotto, new Prodotto(idProdotto, quantita, prezzo));
    }

    // Thread per gestire richieste di acquisto
    class GestoreRichieste extends Thread {
        @Override
        public void run() {
            try (ServerSocket server = new ServerSocket(portaNegozi)) {
                while (true) {
                    Socket socket = server.accept();
                    Thread gestoreRichiesta = new Thread(() -> {
                        try (BufferedReader br = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                             PrintWriter pw = new PrintWriter(socket.getOutputStream(), true)) {
                            String richiesta = br.readLine();
                            String[] parts = richiesta.split(", ");
                            String idProdotto = parts[0];
                            int quantitaRichiesta = Integer.parseInt(parts[1]);
                            double prezzoMassimo = Double.parseDouble(parts[2]);

                            Prodotto prodotto = inventario.get(idProdotto);
                            if (prodotto != null && prodotto.getQuantita() >= quantitaRichiesta &&
                                    prodotto.getPrezzo() <= prezzoMassimo) {
                                // Risponde con l'offerta
                                pw.println(idNegozio + ", " + prodotto.getPrezzo());
                                // Aggiorna la quantità del prodotto
                                synchronized (prodotto) {
                                    prodotto.vendi(quantitaRichiesta);
                                }
                            } else {
                                // Nessuna offerta
                                pw.println("");
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    });
                    gestoreRichiesta.start();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    // Thread per gestire notifiche dal server
    class GestoreNotifiche extends Thread {
        @Override
        public void run() {
            try (DatagramSocket socket = new DatagramSocket(portaNotifiche)) {
                byte[] buffer = new byte[1024];
                while (true) {
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    socket.receive(packet);
                    String notifiche = new String(packet.getData(), 0, packet.getLength());
                    System.out.println("Notifica ricevuta dal server: \n" + notifiche);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void avvia() {
        new GestoreRichieste().start();
        new GestoreNotifiche().start();
    }

    // Classe interna per rappresentare un prodotto
    static class Prodotto {
        private String idProdotto;
        private int quantita;
        private double prezzo;

        public Prodotto(String idProdotto, int quantita, double prezzo) {
            this.idProdotto = idProdotto;
            this.quantita = quantita;
            this.prezzo = prezzo;
        }

        public String getIdProdotto() {
            return idProdotto;
        }

        public int getQuantita() {
            return quantita;
        }

        public double getPrezzo() {
            return prezzo;
        }

        public void vendi(int quantitaVenduta) {
            if (quantita >= quantitaVenduta) {
                quantita -= quantitaVenduta;
            }
        }
    }

    public static void main(String[] args) {
        Negozio negozio = new Negozio("Negozio1");
        negozio.aggiungiProdotto("Smartphone XYZ", 10, 130.0);
        negozio.aggiungiProdotto("Laptop ABC", 5, 700.0);
        negozio.avvia();
    }
}

