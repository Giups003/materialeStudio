package appello_08_02_2023;
import java.net.*;
import java.io.*;
import java.util.*;

public class Server {

    private static int progrProtocollo = 1;

    private static int rPort = 3000;
    private static int dPort = 4000;
    private static String gAddress = "230.0.0.1";
    private static int gPort = 5000;

    private Map<Integer, Concorso> concorsi = Collections.synchronizedMap(new HashMap<Integer, Concorso>());
    private Map<Integer, Partecipazione> partecipazioni = Collections.synchronizedMap(new HashMap<Integer, Partecipazione>());

    Thread gestoreRichieste = new Thread(() -> {
        try {
            ServerSocket server = new ServerSocket(rPort);
            while(true) {
                Socket s = server.accept();
                ObjectInputStream ois = new ObjectInputStream(s.getInputStream());
                PrintWriter pw = new PrintWriter(s.getOutputStream(), true);
                Partecipazione p = (Partecipazione) ois.readObject();
                String msg = "";
                int idConcorso = p.getIdConcorso();
                Concorso c = concorsi.get(idConcorso);
                if(c.isAttivo()) {
                    String cf = p.getCf();
                    c.aggiungiPartecipante(cf);
                    int idProtocollo = progrProtocollo;
                    progrProtocollo++;
                    partecipazioni.put(idProtocollo, p);
                    Calendar timestamp = Calendar.getInstance();
                    msg = idProtocollo+" - "+timestamp;
                }else {
                    msg = "NOT_ACCEPTED";
                }
                pw.println(msg);
                s.close();
            }
        }catch(Exception e) {}

    });

    Thread gestoreCancellazioni = new Thread(()->{
        try {
            DatagramSocket socket = new DatagramSocket(dPort);
            while(true) {
                byte[] buf = new byte[128];
                DatagramPacket packet = new DatagramPacket(buf, buf.length);
                socket.receive(packet);
                int idProtocollo = Integer.parseInt(new String(packet.getData()));
                synchronized (partecipazioni) {
                    if(partecipazioni.containsKey(idProtocollo))
                        partecipazioni.remove(idProtocollo);
                }
            }
        }catch (Exception e) {}
    });


    class GestoreConcorso extends Thread {

        Concorso c;

        public GestoreConcorso(Concorso c) {
           this.c = c;
        }

        @Override
        public void run() {
            try{
                int idConcorso = c.getIdConcorso();
                concorsi.put(idConcorso, c);
                MulticastSocket socket = new MulticastSocket();
                Calendar now = Calendar.getInstance();
                Calendar deadline = c.getScadenza();
                long attesa = deadline.getTimeInMillis() - now.getTimeInMillis();
                Thread.sleep(attesa);
                StringBuilder sb = new StringBuilder();
                List<String> vincitori = c.getVincitori();
                sb.append(c.getIdConcorso());
                for(String cf : vincitori) {
                    sb.append(" - ");
                    sb.append(cf);
                }
                byte[] buf = sb.toString().getBytes();
                InetAddress group = InetAddress.getByName(gAddress);
                DatagramPacket packet = new DatagramPacket(buf, buf.length, group, gPort);
                socket.send(packet);
                socket.close();
            }catch(Exception e) {}
        }
    }


    public void aggiungiConcorso(String nome, int postiDisponibili, Calendar scadenza) {
        Concorso c = new Concorso(nome, postiDisponibili, scadenza);
        new GestoreConcorso(c).start();
    }

    public void avvia() {
        gestoreRichieste.start();
        gestoreCancellazioni.start();
    }





}
