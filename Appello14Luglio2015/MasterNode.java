package it.unical.dimes.reti.usermade.Appello14Luglio2015;

import java.io.*;
import java.net.*;
import java.util.*;

public class MasterNode {

    private HashMap<Integer, InetAddress> indirizziServer;
    private final static int k=4;

    private static int portClientTCP=2000,
            portClientUDP=4000,
            portServerTCP=3000,
            serverTCP=5000;
    private Map<Integer, InetAddress> indirizziClient; //<ID process, IP client>


    public MasterNode(HashMap<Integer, InetAddress> s) {
        indirizziServer = s;
        indirizziClient = Collections.synchronizedMap(new HashMap<>());
        init();
    }

    private void init() {
        try{
            ServerSocket ss = new ServerSocket(portClientTCP);
            while(true){
                Socket s = ss.accept();
                new ClientHandler(s).start();
            }
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    class ClientHandler extends Thread{

        private int idProc;
        private List<String > op;
        private Socket client;

        public ClientHandler(Socket s) {
            this.client = s;
            System.out.println("ClientHandler avviato.");
            op = new LinkedList<>();
        }

        public void run(){
            try{
                    System.out.println("Connessione col client.");
                    ObjectInputStream ois = new ObjectInputStream(client.getInputStream());
                    Processo p = (Processo) ois.readObject();
                    System.out.println("Ho ricevuto il processo "+p.toString());
                    idProc= p.getId();
                    op = p.getOperazioni();

                    indirizziClient.put(idProc, client.getInetAddress());
                    System.out.println("Client memorizzato correttamente. Chiudo il canale.");

                    inviaProcesso();



            }catch(IOException e){
                e.printStackTrace();
            }catch(ClassNotFoundException e){
                e.printStackTrace();
            }
        }

        private void inviaProcesso(){
            try{
                for(String s : op){
                    String[] pro = s.split("_");
                    int id = Integer.parseInt(pro[1]);
                    InetAddress server = indirizziServer.get(id);
                    Socket req = new Socket(server, serverTCP);
                    System.out.println("Mi sono connesso al server "+id+".");
                    PrintWriter pw = new PrintWriter(req.getOutputStream(), true);
                    String msg = "idProc_"+id;
                    pw.println(msg);
                    System.out.println("Ho inviato la richiesta al server. Attendo la risposta.");
                    req.close();

                    waitForServer(server);

                }
                notificaClient();
            }catch(IOException e){
                e.printStackTrace();
            }
        }

        private void waitForServer(InetAddress server){
            try{
                ServerSocket ss = new ServerSocket(portServerTCP);
                Socket client = ss.accept();
                BufferedReader br = new BufferedReader(new InputStreamReader(client.getInputStream()));
                String res = br.readLine();
                System.out.println("Il server "+server+" ha risposto con "+res);

                client.close();
                ss.close();
            }catch(IOException e){
                e.printStackTrace();
            }
        }

        private void notificaClient(){
            try{
                String finish = "Processo eseguito.";
                byte[] buf = new byte[256];
                buf = finish.getBytes();
                DatagramSocket ds = new DatagramSocket();
                DatagramPacket dp = new DatagramPacket(buf, buf.length, indirizziClient.get(idProc), portClientUDP);
                ds.send(dp);
                System.out.println("Ho inviato la notifica di terminazione al client.");

            }catch(IOException e){
                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args){
        try {
            HashMap<Integer, InetAddress> ind = new HashMap<>();

            for (int i = 0; i <= k; i++) {
                String add = "127.0." + i + ".5";
                ind.put(i, InetAddress.getByName(add));
            }

            MasterNode mn = new MasterNode(ind);
        }catch(IOException e){
            e.printStackTrace();
        }
    }

}
