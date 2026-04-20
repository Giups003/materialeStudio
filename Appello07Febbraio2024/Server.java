package it.unical.dimes.reti.usermade.Appello07Febbraio2024;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.Semaphore;

public class Server {

    private final static int songTCP = 3000;
    private final static int submissionTCP = 4000;
    private final static int submissionUDP = 4000;
    private final static String serverAddress = "127.0.13.2";
    protected static int ID=0;
    protected List<Canzone> canzoni;
    private ServerSocket serverSocketSong, serverSocketSubmission;
    private Socket socketSong, socketSubmission;
    protected DatagramSocket ds;
    private final static int startHour = 8;
    private final static int endHour = 13;
    private Semaphore mutex = new Semaphore(1);
    private Semaphore mutexSub = new Semaphore(1);

    protected List<InetAddress> addresses;

    protected Map<String, InetAddress> submitted; //<keywords/author, address>


    public Server() {
        canzoni = Collections.synchronizedList(new LinkedList<>());
        addresses = Collections.synchronizedList(new LinkedList<>());
        submitted = Collections.synchronizedMap(new HashMap<>());
        init();
    }

    public void init() {
        serverSocketSong = null;
        serverSocketSubmission = null;
        socketSong = null;
        try {
            serverSocketSong = new ServerSocket(songTCP);

            serverSocketSubmission = new ServerSocket(submissionTCP);

            if (isWithinTimeRange(startHour, endHour)) {
                while (true) {
                    socketSong = serverSocketSong.accept();
                    System.out.println("Server socket open for songs");
                    new RequestHandler(socketSong, songTCP).start();
                    new SubmissionHandler().start();
                }
            } else {
                System.out.println("Server closed");
                serverSocketSong.close();
                serverSocketSubmission.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    private boolean isWithinTimeRange(int start, int end) {
        Calendar now = Calendar.getInstance();
        if(now.get(Calendar.HOUR_OF_DAY) < start || now.get(Calendar.HOUR_OF_DAY) > end) return false;
        return true;
    }


    class RequestHandler extends Thread {
        private Socket client;
        private int port;
        private Canzone add = null;

        public RequestHandler(Socket s, int p) {
            client = s;
            port = p;
        }

        public void run() {
            Canzone canzone = riceviCanzone();
            boolean accettato=false;
            if(canzone != null) accettato=true;
            try {
                rispondi(accettato, port, canzone);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

        private Canzone riceviCanzone() {
            Canzone canz = null;
            try {

                ObjectInputStream ois = new ObjectInputStream(client.getInputStream());
                 canz = (Canzone) ois.readObject();

                ArrayList<String> blocks = divide(canz.getTesto());

                //controlli sulla canzone
                for(String s : blocks){
                    for (Canzone c : canzoni) {
                        if(c.getTesto().contains(s)) return null;
                    }
                }
                for(Canzone c : canzoni){
                    if(esisteAutore(canz.getAutori(), c.getAutori()) && c.getTitolo().equals(canz.getTitolo())) return null;
                }

            } catch (IOException e) {
                e.printStackTrace();
            } catch (ClassNotFoundException e) {
                e.printStackTrace();
            }finally{
                return canz;
            }
        }

        private ArrayList<String> divide(String s){
            ArrayList<String> res = new ArrayList<>();
            return res;
        }

        private boolean esisteAutore(List<String> a1, List<String> a2){
            for(String s1 : a1){
                if(a2.contains(s1)) return true;
            }
            return false;
        }
        private void rispondi(boolean accettato, int port, Canzone canzone) throws InterruptedException {
            if(accettato){
                System.out.println("Canzone accettata.");
                mutex.acquire();
                ID++;
                String resp = "ID: "+ID;
                canzone.setId(ID);
                canzoni.add(canzone);
                mutex.release();
                try {
                    PrintWriter pw = new PrintWriter(client.getOutputStream(), true);
                    pw.println(resp);
                    System.out.println("Ho inviato l'accettazione: "+resp);

                    //invio la notifica sul canale UDP
                    mutex.acquire();
                    if(addresses.size()!=0) {
                        for (String a : canzone.getAutori()) {
                            addresses.add(submitted.get(a));
                        }
                        for (String tag : canzone.getTag()) {
                            addresses.add(submitted.get(tag));
                        }
                        //invia agli iscritti
                        String msg = canzone.toString();
                        byte[] buf = new byte[256];
                        buf = msg.getBytes();
                        for(InetAddress a : addresses){
                            DatagramSocket data = new DatagramSocket();
                            DatagramPacket dp = new DatagramPacket(buf, buf.length, a, submissionUDP);
                            data.send(dp);
                        }
                        System.out.println("Ho inviato la notifica sul canale UDP");
                    }
                    mutex.release();



                }catch(IOException e){
                    e.printStackTrace();
                }
            }else{
                System.out.println("Canzone rifiutata.");
                try {
                    PrintWriter pw = new PrintWriter(client.getOutputStream(), true);
                    pw.println("rejected.");

                }catch(IOException e){
                    e.printStackTrace();
                }
            }
        }
    }

    class SubmissionHandler extends Thread {

        public SubmissionHandler() {
        }

        public void run() {
            try{
                socketSubmission = serverSocketSubmission.accept();
                System.out.println("Server socket open for submissions");
                System.out.println("Avviato");
                BufferedReader br = new BufferedReader(new InputStreamReader(socketSubmission.getInputStream()));
                String key = br.readLine();
                System.out.println("Ho ricevuto una sottomissione con chiave:"+key);

                mutexSub.acquire();
                submitted.put(key, socketSubmission.getInetAddress());
                mutexSub.release();
                System.out.println("Iscrizione effettuata.");
                socketSubmission.close();

            }catch(IOException e){
                e.printStackTrace();
            }catch(InterruptedException e){
                e.printStackTrace();
            }
        }

    }


    public static void main(String[] args) {
        Server server = new Server();
    }
}

