package appello_18_03_2021;
import java.util.*;
import java.net.*;
import java.io.*;
import java.util.concurrent.TimeUnit;

public class Server {

    private static final int portaRichieste = 1111;
    private static final int portaNegozi = 2222;
    private static final int portaNotifiche = 3333;

    private Map<InetAddress, List<Offerta>> negoziNoti;

    public Server(InetAddress... negozi) {
        negoziNoti = Collections.synchronizedMap(new HashMap<>());
        for(InetAddress ip : negozi) {
            negoziNoti.put(ip, Collections.synchronizedList(new LinkedList<>()));
        }
    }

    private Offerta inoltraRichiesta(String request) throws IOException{
        Offerta ret = null;
        String[] parts = request.split(", ");
        String idProdotto = parts[0];
        int quantita = Integer.parseInt(parts[1]);
        double prezzoMassimo = Double.parseDouble(parts[2]);
        for(InetAddress ip : negoziNoti.keySet()) {
           try {
               Socket s = new Socket(ip, portaNegozi);
               BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()));
               PrintWriter pw = new PrintWriter(s.getOutputStream(), true);
               pw.println(request);
               s.setSoTimeout(60 * 1000);
               String msg = br.readLine();
               String[] msgParts = msg.split(", ");
               String idNegozio = msgParts[0];
               double prezzoAcquisto = Double.parseDouble(msgParts[1]);
               if(prezzoAcquisto <= prezzoMassimo) {
                   ret = new Offerta(idNegozio, ip, idProdotto, quantita, prezzoAcquisto);
                   prezzoMassimo = prezzoAcquisto;
               }
           }catch(SocketTimeoutException e) {
               continue;
           }
        }
        return ret;
    }

    class GestoreRichieste extends Thread {
        @Override
        public void run() {
            try{
                ServerSocket server = new ServerSocket(portaRichieste);
                while(true) {
                    Socket s = server.accept();
                    Thread gestoreRichiesta = new Thread(()->{
                        try{
                            BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()));
                            PrintWriter pw = new PrintWriter(s.getOutputStream(), true);
                            String request = br.readLine();
                            Offerta offertaMigliore = inoltraRichiesta(request);
                            String msg = "";
                            if(offertaMigliore==null)
                                msg = "Nessuna offerta e' arrivata";
                            else {
                                msg = offertaMigliore.getIdNegozio()+", "+offertaMigliore.getPrezzoAcquisto();
                                InetAddress ip = offertaMigliore.getIpNegozio();
                                List<Offerta> lista = negoziNoti.get(ip); //thread safe
                                lista.add(offertaMigliore); //thread safe
                            }
                            pw.println(msg);
                            pw.close();
                            br.close();
                            s.close();
                        }catch(Exception e) {}
                    });
                    gestoreRichiesta.start();
                }
            }catch(Exception e) {}
        }
    }

    class GestoreNotifiche extends Thread {
        @Override
        public void run() {
            try{
                long attesa = TimeUnit.HOURS.toMillis(24);
                DatagramSocket socket = new DatagramSocket();
                while(true) {
                    Thread.sleep(attesa);
                    for(InetAddress ip : negoziNoti.keySet()) { //il key set non viene mai aggiornato o modificato, operazione thread safe
                        List<Offerta> lista = negoziNoti.get(ip);
                        double importoTotale = 0.0;
                        int prodottiVenduti = 0;
                        synchronized (lista) {
                            for(Offerta o : lista) {
                                prodottiVenduti+=o.getQuantita();
                                importoTotale+=o.getImportoVendita();
                            }
                            lista.clear();
                        }
                        String msg = "Numero di prodotti venduti: "+prodottiVenduti +
                                "\nIncasso totale: "+importoTotale;
                        byte[] buf = msg.getBytes();
                        DatagramPacket packet = new DatagramPacket(buf, buf.length, ip, portaNotifiche);
                        socket.send(packet);
                    }
                }
            }catch(Exception e) {}
        }
    }

    public void avvia() throws Exception {
        new GestoreRichieste().start();
        new GestoreNotifiche().start();
    }

    public static void main(String[] args) {
        try {
            // Configurazione del server
            String serverHost = "localhost";
            InetAddress serverAddress = InetAddress.getByName(serverHost);

            // Configurazione dei negozi noti (esempio di negozi con indirizzi locali)
            int numNegozi = 3; // Numero di negozi noti
            InetAddress[] negozi = new InetAddress[numNegozi];
            negozi[0] = InetAddress.getByName("127.0.0.1"); // Negozio 1
            negozi[1] = InetAddress.getByName("127.0.0.2"); // Negozio 2
            negozi[2] = InetAddress.getByName("127.0.0.3"); // Negozio 3

            // Creazione e avvio del server
            Server server = new Server(negozi);
            System.out.println("Server in esecuzione su: " + serverHost + " (" + serverAddress + ")");
            server.avvia();
        } catch (Exception e) {
            System.err.println("Errore durante l'avvio del server: " + e.getMessage());
            e.printStackTrace();
        }
    }



}
