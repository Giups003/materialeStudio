package appello_14_06_2022;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Server {

    private static final int portaOfferte = 3000;
    private static final String gAddress = "230.0.0.1";
    private static final int gPort = 6000;
    private static final int portaCandidature = 4000;
    private static final int portaAzienda = 5000;

    private static AtomicInteger progr = new AtomicInteger(1);

    private Map<Integer, Offerta> offerteRicevute;
    private Map<String, InetAddress> aziende;

    public Server() {
        offerteRicevute = Collections.synchronizedMap(new HashMap<Integer, Offerta>());
        aziende = Collections.synchronizedMap(new HashMap<String, InetAddress>());
    }

    class GestoreScadenze extends Thread {
        int id;

        public GestoreScadenze(int id) {
            this.id = id;
        }

        @Override
        public void run() {
            try {
                long attesa = TimeUnit.DAYS.toMillis(30);
                Thread.sleep(attesa);
                offerteRicevute.remove(id);
            }catch(Exception e) {}
        }

    }

    private void notificaMulticast(Offerta offerta) throws Exception{
        MulticastSocket socket = new MulticastSocket();
        InetAddress group = InetAddress.getByName(gAddress);
        String msg = offerta.getId()+"-"+offerta.getSettoreLavorativo()+"-"+offerta.getTipo()+"-"+offerta.getRAL();
        byte[] buf = msg.getBytes();
        DatagramPacket packet = new DatagramPacket(buf, buf.length, group, gPort);
        socket.send(packet);
        socket.close();
    }

    private void riceviOfferte() throws Exception{
        ServerSocket server = new ServerSocket(portaOfferte);
        while(true) {
            Socket s = server.accept();
            Thread gestoreOfferta = new Thread(()->{
                try {
                    ObjectInputStream ois = new ObjectInputStream(s.getInputStream());
                    PrintWriter pw = new PrintWriter(s.getOutputStream(), true);
                    Offerta offerta = (Offerta)ois.readObject();
                    int id = progr.getAndAdd(1);
                    offerta.setId(id);
                    offerteRicevute.put(id, offerta);
                    notificaMulticast(offerta);
                    new GestoreScadenze(id).start();
                    String pIva = offerta.getpIvaAzienda();
                    aziende.put(pIva, s.getInetAddress());
                    pw.println(id);
                    pw.close();
                    ois.close();
                    s.close();
                }catch(Exception e) {}
            });
            gestoreOfferta.start();
        }
    }

    class GestoreCandidature extends Thread {
        @Override
        public void run() {
            try {
                ServerSocket server = new ServerSocket(portaCandidature);
                while(true) {
                    Socket s = server.accept();
                    Thread gestoreCandidatura = new Thread(()->{
                       try {
                           BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()));
                           String candidatura = br.readLine();
                           //id-curriculum
                           br.close();
                           s.close();
                           String[] parts = candidatura.split("-");
                           int id = Integer.parseInt(parts[0]);
                           Offerta offerta = offerteRicevute.get(id);
                           if(offerta != null) {
                               InetAddress addr = aziende.get(offerta.getpIvaAzienda());
                               Socket socketAzienda = new Socket(addr, portaAzienda);
                               PrintWriter pw = new PrintWriter(socketAzienda.getOutputStream(), true);
                               pw.println(candidatura);
                               pw.close();
                               socketAzienda.close();
                           }
                       }catch(Exception e) {}
                    });
                    gestoreCandidatura.start();
                }
            }catch(Exception e) {}
        }
    }

    public void avvia() throws Exception {
        new GestoreCandidature().start();
        riceviOfferte();
    }

    public static void main(String[] args) throws Exception{
        new Server().avvia();
    }

}
