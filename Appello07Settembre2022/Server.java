package it.unical.dimes.reti.usermade.Appello07Settembre2022;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.*;
import java.util.*;
import java.util.concurrent.Semaphore;

public class Server {
    private final static int portSTART=3000, portMUL=5000, portCONN=4000;
    private final static String add = "230.0.0.1";
    private Map<String, Integer> postiLiberi; //<categoria, #posti>
    private Map<Integer, Integer> clients; //<ID, password>
    private final static int START_PRENOTAZIONI=8, END_PRENOTAZIONI=9, START_RICEVIMENTI=9, END_RICEVIMENTI=14;
    private static int ID=0;
    private Semaphore mutex = new Semaphore(1);

    private InetAddress group;

    public Server(){
        try{
            group = InetAddress.getByName(add);
            clients= Collections.synchronizedMap(new HashMap<>());
            postiLiberi = Collections.synchronizedMap(new HashMap<>());
            postiLiberi.put("fiscale", 20);
            postiLiberi.put("catasto", 20);
            postiLiberi.put("sociale", 20);
            postiLiberi.put("scuola", 20);
            init();
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    private void init(){
        try{
            ServerSocket serverSocket = new ServerSocket(portSTART);
            while(true){
                Socket socket = serverSocket.accept();
                new ClientHandler(socket).start();
            }
        }catch(IOException e){
            e.printStackTrace();
        }

    }

    class ClientHandler extends Thread{
        Calendar now;
        Socket client;

        public ClientHandler(Socket socket){
            this.client = socket;
            System.out.println("Client Handler avviato.");
        }

        public void run(){
            try{
                Calendar start = Calendar.getInstance();
                int time = start.get(Calendar.HOUR_OF_DAY);

                if( time>=START_PRENOTAZIONI && time<END_PRENOTAZIONI){
                    client.setSoTimeout((END_PRENOTAZIONI-time)*1000*60*60);

                        BufferedReader br = new BufferedReader(new InputStreamReader(client.getInputStream()));
                        String[] splitted = br.readLine().split("_");
                        String req = splitted[1];

                        String res = "";
                        PrintWriter pw = new PrintWriter(client.getOutputStream(), true);


                        System.out.println("Richiesta valida.");
                        mutex.acquire();
                        if(postiLiberi.containsKey(req)){
                            int num = postiLiberi.get(req);
                            if(num > 0){
                                ID++;
                                int password = new Random().nextInt();
                                clients.put(ID, password);
                                res = ID+"_"+password;
                                System.out.println("Prenotazione effettuata: "+res);
                                num--;
                                postiLiberi.put(req, num);
                            }else{
                                System.out.println("Posti finiti.");
                                res = "ERR_CONNECTION_REFUSED";
                            }
                        }else {
                            res = "ERR_CONNECTION_REFUSED";
                        }
                        mutex.release();

                        pw.println(res);
                        client.close();

                }else if(time >= START_RICEVIMENTI && time< END_RICEVIMENTI){
                    avviaRicevimenti();
                }
            }catch(IOException e){
                e.printStackTrace();
                avviaRicevimenti();
            }catch(InterruptedException e){
                e.printStackTrace();
            }
        }

        private void avviaRicevimenti(){
            System.out.println("Avvio ricevimenti.");
            try{
                MulticastSocket ms = new MulticastSocket();
                byte[] buf = new byte[256];

                for(Integer turn : clients.keySet()){
                    String res = "id_"+turn+"_";
                    buf = res.getBytes();
                    DatagramPacket dp = new DatagramPacket(buf, buf.length, group, portMUL);
                    ms.send(dp);
                    System.out.println("Ho inviato la notifica per il ricevimento con id "+turn);

                    attendiRisposta();
                }

            }catch(IOException e){
                e.printStackTrace();
            }
        }

        private void attendiRisposta(){
            try{
                ServerSocket server = new ServerSocket(portCONN);
                int time = new Random().nextInt(((30-10)+1)+10);
                server.setSoTimeout(30*1000); //attende risposta per 30 secondi
                Socket client = server.accept();
                server.setSoTimeout(time*1000);

                BufferedReader br = new BufferedReader(new InputStreamReader(client.getInputStream()));
                String[] res = br.readLine().split("_");
                int id = Integer.parseInt(res[0]);
                int pass = Integer.parseInt(res[1]);
                String msg ;
                if(!clients.containsKey(id) || !clients.get(id).equals(pass)){
                    msg = "Inesistente.";
                }else{
                    msg ="some_link";
                }

                PrintWriter pw = new PrintWriter(client.getOutputStream(), true);
                pw.println(msg);

                System.out.println("Ho inviato "+msg+" al client");

                Thread.sleep(time*1000*60); //la riunione dura un tempo casuale tra 10 e 30 minuti
                client.close();
                server.close();

            }catch(IOException e){
                e.printStackTrace();
            }catch(InterruptedException e){
                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args){
        new Server();
    }
}
