package appello_16_09_2024;
import java.io.*;
import java.net.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Server {

    private static AtomicInteger progrPrenotazioni = new AtomicInteger(1);


    private int portaPrenotazioni;
    private int portaCancellazioni;
    private int gPort;
    private InetAddress gAddress;

    private Map<Integer, Volo> voli;
    private Map<Integer, Prenotazione> prenotazioni;

    public Server(int portaPrenotazioni, int portaCancellazioni, int gPort, String gAddress) throws Exception{
        this.portaPrenotazioni = portaPrenotazioni;
        this.portaCancellazioni = portaCancellazioni;
        this.gPort = gPort;
        this.gAddress = InetAddress.getByName(gAddress);
        voli = Collections.synchronizedMap(new HashMap<Integer, Volo>());
        prenotazioni = Collections.synchronizedMap(new HashMap<Integer, Prenotazione>());
    }

    class GestorePrenotazione extends Thread {
        Socket s;

        public GestorePrenotazione(Socket incoming) {
            s = incoming;
        }

        @Override
        public void run() {
            try {
                ObjectInputStream ois = new ObjectInputStream(s.getInputStream());
                PrintWriter pw = new PrintWriter(s.getOutputStream(), true);
                Prenotazione p = (Prenotazione) ois.readObject();
                String msg = "";
                //analisi prenotazione
                Random random = new Random();
                long attesa = random.nextInt(3*60*1000) + 1 + 2*60*1000;
                Thread.sleep(attesa);
                synchronized(voli) {
                    Volo v = voli.get(p.getIdVolo());
                    if(v.isPrenotabile()) {
                        v.aggiungiPrenotazione();
                        int id = progrPrenotazioni.getAndAdd(1);
                        p.setIdPrenotazione(id);
                        prenotazioni.put(id, p);
                        msg = "Prenotazione accettata e registrata con identificativo "+id;
                    }else {
                        msg = "Prenotazione rifiutata";
                    }
                }
                pw.println(msg);
                s.close();
            }catch(Exception e) {}
        }
    }

    class ServizioPrenotazioni extends Thread {

        @Override
        public void run() {
            try {
                ServerSocket server = new ServerSocket(portaPrenotazioni);
                while(true) {
                    Socket incoming = server.accept();
                    new GestorePrenotazione(incoming).start();
                }
            }catch(Exception e) {}
        }
    }

    class GestoreCancellazione extends Thread {

        Socket s;

        public GestoreCancellazione(Socket incoming) {
            s = incoming;
        }

        @Override
        public void run() {
            try {
                ObjectInputStream ois = new ObjectInputStream(s.getInputStream());
                PrintWriter pw = new PrintWriter(s.getOutputStream(), true);
                Cancellazione c = (Cancellazione) ois.readObject();
                int idPrenotazione = c.getIdPrenotazione();
                String msg = "";
                if(prenotazioni.containsKey(idPrenotazione)) {
                    Prenotazione p = prenotazioni.get(idPrenotazione);
                    prenotazioni.remove(idPrenotazione);
                    int idVolo = p.getIdVolo();
                    synchronized (voli) {
                        Volo v = voli.get(idVolo);
                        v.rimuoviPrenotazione();
                    }
                    msg = "Prenotazione rimossa con successo";
                }else {
                    msg = "Prenotazione non trovata";
                }

                pw.println(msg);
                s.close();
            }catch (Exception e) {}
        }
    }

    class ServizioCancellazioni extends Thread {

        @Override
        public void run() {
            try {
                ServerSocket server = new ServerSocket(portaCancellazioni);
                while(true) {
                    Socket incoming = server.accept();
                    new GestoreCancellazione(incoming).start();
                }
            }catch(Exception e) {}
        }
    }



    class ServizioNotifica extends Thread {

        @Override
        public void run() {
            try {
                MulticastSocket socket = new MulticastSocket();

                while(true) {
                    synchronized (voli) {
                        for(Map.Entry e : voli.entrySet()) {
                            Volo v = (Volo) e.getValue();
                            if(v.isPrenotabile()) {
                                String msg = "Sono disponibili sul volo '"+v.getIdVolo()+"' "+v.getPostiDisponibili()+" posti\n";
                                byte[] buf = msg.getBytes();
                                DatagramPacket packet = new DatagramPacket(buf, buf.length, gAddress, gPort);
                                socket.send(packet);
                            }
                        }
                    }
                    long attesa = TimeUnit.HOURS.toMillis(24);
                    Thread.sleep(attesa);
                }
            }catch(Exception e) {}
        }
    }

    public void avvia() {
        new ServizioPrenotazioni().start();
        new ServizioCancellazioni().start();
        new ServizioNotifica().start();
    }

    public void aggiungiVolo(Volo v) {
        voli.put(v.getIdVolo(), v);
    }

    public static void main(String[] args) throws Exception {
        int portaPrenotazioni = 6000;
        int portaCancellazioni = 8000;
        int gPort = 9000;
        String gAddress = "230.0.0.1";
        //la mappa voli si suppone popolata
        Server s = new Server(portaPrenotazioni, portaCancellazioni, gPort, gAddress);
        s.avvia();
    }



}
