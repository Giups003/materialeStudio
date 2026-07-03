package appello_15_01_2025;
import java.net.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class ServerTorneo {

    private static final int tPort = 6666;
    private static final String gAddress = "239.255.0.1";
    private static final int gPort = 5000;

    private AtomicInteger count = new AtomicInteger(0);

    private Map<String, RecordClassifica> classifica;
    private List<Partita> partite;

    public ServerTorneo() {
        classifica = Collections.synchronizedMap(new HashMap<String, RecordClassifica>());
        partite = Collections.synchronizedList(new LinkedList<Partita>());
    }

    public void richiediRichieste() throws Exception{
        ServerSocket server = new ServerSocket(tPort);
        while(true) {
            Socket s = server.accept();
            Thread t = new Thread(()->{
                try {
                    BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()));
                    PrintWriter pw = new PrintWriter(s.getOutputStream(),true);
                    String line="";
                    for(int i=0; i<2; i++) {
                        line = br.readLine();
                    }
                    if(line.equals("RICHIEDI_CLASSIFICA")) {
                        inviaClassifica(s);
                    }else if(line.equals("INSERISCI_RISULTATO")) {
                        if(count.get()>=5) {
                            pw.println("server sovraccarico");
                            s.close();
                        }else
                            inserisciRisultato(s);
                    }

                }catch (Exception e) {}
            });
            t.start();
        }
    }

    public void servizioNotifica() {
        Thread t = new Thread(()->{
            long attesa = TimeUnit.MINUTES.toMillis(10);
            try {
                MulticastSocket socket = new MulticastSocket();
                InetAddress group = InetAddress.getByName(gAddress);
                while(true) {
                    Thread.sleep(attesa);
                    int goalTotali = 0;
                    String msg="";
                    synchronized (partite) {
                        for(Partita p : partite) {
                            goalTotali+=p.getGoalCasa();
                            goalTotali+=p.getGoalOspite();
                        }
                        int partiteTotali = partite.size();
                        double mediaGoal = (double)goalTotali/partiteTotali;
                        msg = "Partite registrate: "+partiteTotali+"\nMedia goal: "+mediaGoal;
                        partite.clear();
                    }
                    byte[] buf = msg.getBytes();
                    DatagramPacket packet = new DatagramPacket(buf, buf.length, group, gPort);
                    socket.send(packet);
                }
            }catch (Exception e) {}
        });
        t.start();
    }

    private void inserisciRisultato(Socket s) throws Exception{
        //idClient codOperazione codPartita squadraCasa SquadraOspite goalC goalO yyyy-mm-dd hh:mm
        count.incrementAndGet();
        ObjectInputStream ois = new ObjectInputStream(s.getInputStream());
        PrintWriter pw = new PrintWriter(s.getOutputStream(), true);
        Partita p = (Partita) ois.readObject();
        partite.add(p);
        String codPartite = p.getCodice();
        String squadraCasa = p.getSquadraCasa();
        String squadraOspite = p.getSquadraOspite();
        int goalCasa = p.getGoalCasa();
        int goalOspite = p.getGoalOspite();
        String dataOra = p.getDataOra();
        boolean flag;
        synchronized(classifica) {
            flag = classifica.containsKey(squadraCasa) && classifica.containsKey(squadraOspite);
        }
        String msg="";
        if(flag) {
            int puntiCasa=0;
            int puntiOspite=0;
            if(goalCasa==goalOspite) {
                puntiCasa++;
                puntiOspite++;
            }else if(goalCasa>goalOspite) {
                puntiCasa+=3;
            }else {
                puntiOspite+=3;
            }
            synchronized(classifica) {
                RecordClassifica recordCasa = classifica.get(squadraCasa);
                RecordClassifica recordOspite = classifica.get(squadraOspite);

                recordCasa.goalFatti += goalCasa;
                recordCasa.goalSubiti += goalOspite;
                recordCasa.punti += puntiCasa;

                recordOspite.goalFatti += goalOspite;
                recordOspite.goalSubiti += goalCasa;
                recordOspite.punti+=puntiOspite;
            }
            msg = "OK";

        }else {
            msg = "Errore";
        }
        pw.println(msg);
        ois.close();
        pw.close();
        s.close();
        count.decrementAndGet();
    }

    private void inviaClassifica(Socket s) throws Exception{
       ObjectOutputStream oos = new ObjectOutputStream(s.getOutputStream());
       synchronized (classifica) {
           oos.writeObject(new HashMap<String, RecordClassifica>(classifica));
       }
       oos.flush();
       oos.close();
       s.close();
    }





}
