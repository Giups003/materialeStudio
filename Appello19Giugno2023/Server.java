package it.unical.dimes.reti.usermade.Appello19Giugno2023;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.Semaphore;

public class Server {

    private final static int portAzienda=3000;
    private final static int portMulticast=5000, portUtente=4000;
    private final static String multicastAdd= "230.0.0.1", serverAdd= "127.0.4.1";
    private InetAddress group;
    private Semaphore mutex = new Semaphore(1);

    private Map<Integer, InetAddress> aziende; //<ID sondaggio, indirizzo azienda>
    private Map<Integer, Sondaggio> sondaggi;

    private ServerSocket serverAzienda, serverUtente;
    private MulticastSocket multicast;
    private Map<Sondaggio, Boolean> sondaggiAttivi;


    public Server(){
        aziende = Collections.synchronizedMap(new HashMap<>());
        sondaggi = Collections.synchronizedMap(new HashMap<>());
        sondaggiAttivi = Collections.synchronizedMap(new HashMap<>());
        init();
    }

    private void init(){
        try{
            group = InetAddress.getByName(multicastAdd);
            serverAzienda = new ServerSocket(portAzienda);
            serverUtente = new ServerSocket(portUtente);
            multicast = new MulticastSocket(portMulticast);
            multicast.joinGroup(group);

            while(true){
                Socket sAzienda = serverAzienda.accept();
                new AziendaHandler(sAzienda).start();
            }
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    class AziendaHandler extends Thread{
        private Socket sAzienda;
        private List<Integer> risposteSI, risposteNO;

        public AziendaHandler(Socket sAzienda){
            this.risposteSI = Collections.synchronizedList(new LinkedList<>());
            this.risposteNO = Collections.synchronizedList(new LinkedList<>());
            this.sAzienda = sAzienda;
        }

        public void run(){
            Sondaggio s = null;
            try{
                System.out.println("Azienda Handler avviato.");
                ObjectInputStream ois = new ObjectInputStream(sAzienda.getInputStream());
                s = (Sondaggio) ois.readObject();
                int ID = s.getId();
                String nome = s.getNome();
                aziende.put(ID, sAzienda.getInetAddress());
                sondaggi.put(s.getId(), s);
                sondaggiAttivi.put(s, true);
                for(int i=0; i<s.getDomande().size(); i++){
                    risposteSI.add(0);
                    risposteNO.add(0);
                }

                String res = ID+"_"+nome;
                byte[] buf = new byte[256];
                buf = res.getBytes();
                DatagramPacket dp = new DatagramPacket(buf, buf.length, group, portMulticast);
                multicast.send(dp);
                System.out.println("Ho inviato il sondaggio sul gruppo multicast.");

                while(true){
                    Socket sUtente = serverUtente.accept();
                    new UtenteHandler(sUtente, sAzienda, risposteSI, risposteNO).start();
                }


            }catch(IOException e){
                e.printStackTrace();
            }catch(ClassNotFoundException e){
                e.printStackTrace();
            }
        }
    }

    class UtenteHandler extends Thread{
        private Socket sUtente, sAzienda;
        private List<Integer> risposteSI, risposteNO;


        public UtenteHandler(Socket sUtente, Socket sAzienda, List<Integer> risposteSI, List<Integer> risposteNO){
            this.sUtente = sUtente;
            this.sAzienda = sAzienda;
            this.risposteSI = risposteSI;
            this.risposteNO = risposteNO;

        }

        public void run(){
            System.out.println("UtenteHandler avviato.");
            Sondaggio res = null;
            try{
                sUtente.setSoTimeout(60*1000);
                System.out.println("Timer impostato tra un'ora.");

                BufferedReader in = new BufferedReader(new InputStreamReader(sUtente.getInputStream()));
                int id = Integer.parseInt(in.readLine());
                System.out.println("Ho ricevuto la richiesta per il sondaggio "+id);


                if(!sondaggiAttivi.get(sondaggi.get(id))){
                    System.out.println("Il sondaggio è scaduto.");
                    res = new Sondaggio(sondaggi.get(id).getId(), sondaggi.get(id).getNome(), new LinkedList<>());
                    ObjectOutputStream oos = new ObjectOutputStream(sUtente.getOutputStream());
                    oos.writeObject(res);
                    oos.flush();
                    System.out.println("Ho inviato il sondaggio vuoto.");
                }else{
                    res = sondaggi.get(id);
                    ObjectOutputStream oos = new ObjectOutputStream(sUtente.getOutputStream());
                    oos.writeObject(res);
                    oos.flush();
                    System.out.println("Ho inviato il sondaggio "+id);
                    System.out.println("Attendo le risposte dagli utenti.");

                    ObjectInputStream ois = new ObjectInputStream(sUtente.getInputStream());
                    RispostaSondaggio rs = (RispostaSondaggio) ois.readObject();
                    mutex.acquire();
                    System.out.println("Ho ricevuto le risposte.");

                    for(int i=0; i< sondaggi.get(id).getDomande().size() ; i++){
                        if(rs.getRisposte().get(i).equals("SI")){
                            int num = risposteSI.get(i);
                            num++;
                            risposteSI.set(i, num);
                        }
                        if(rs.getRisposte().get(i).equals("NO")) {
                            int num = risposteNO.get(i);
                            num++;
                            risposteNO.set(i, num);
                        }
                    }
                    mutex.release();
                    inviaRisposte(res); //solo per test
                }


            }catch(IOException e){
                sondaggiAttivi.put(res, false);
                inviaRisposte(res);
                e.printStackTrace();
            }catch(ClassNotFoundException e){
                e.printStackTrace();
            }catch(InterruptedException e){
                e.printStackTrace();
            }
        }

        private void inviaRisposte(Sondaggio s){
            try{
                PrintWriter pw = new PrintWriter(sAzienda.getOutputStream(), true);
                for(int i=0; i< sondaggi.get(s.getId()).getDomande().size() ; i++){
                    String msg = risposteSI.get(i)+"_"+risposteNO.get(i);
                    pw.println(msg);
                }
                sAzienda.close();

            }catch(IOException e){
                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args){
        Server server = new Server();
    }
}
