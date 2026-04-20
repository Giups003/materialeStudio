package it.unical.dimes.reti.usermade.Appello29Gennaio2016;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Semaphore;

public class Intermediario {
    private final static int portCLIENT=1111, portMUL=2222, portFORN=2222;
    private InetAddress group;
    private Semaphore mutex = new Semaphore(1);

    private final static String groupIP="230.0.0.1";

    public Intermediario() {
        try{
            group = InetAddress.getByName(groupIP);
            init();
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    private void init(){
        new ClientHandler().start();
    }

    class ClientHandler extends Thread{
        private int minPrezzo;
        private int idFornitore;
        private Map<Integer, Integer> offerte; //<idFornitore, prezzoOfferto>

        public ClientHandler(){
            System.out.println("ClientHandler avviato.");
            offerte = Collections.synchronizedMap(new HashMap<>());
            minPrezzo = Integer.MAX_VALUE;
            idFornitore = -1;
        }

        public void run(){
            ServerSocket server;
            try{
                server = new ServerSocket(portCLIENT);
                while(true){
                    Socket client = server.accept();
                    BufferedReader br = new BufferedReader(new InputStreamReader(client.getInputStream()));
                    String req = br.readLine();
                    System.out.println("Ho ricevuto la richiesta "+req);
                    String[] splitted = req.split("_");
                    int prod = Integer.parseInt(splitted[0]);
                    int qta  = Integer.parseInt(splitted[1]);

                    inoltraRichiesta(prod, qta);
                    attendiOfferte();

                    PrintWriter pw = new PrintWriter(client.getOutputStream(), true);
                    String res = idFornitore+"_"+minPrezzo;
                    pw.println(res);
                    System.out.println("Offerta inviata al client.");
                    client.close();
                }
            }catch(IOException e){
                e.printStackTrace();
            }
        }

        private void inoltraRichiesta(int prod, int qta){
            System.out.println("Inoltro la richiesta al gruppo multicast.");
            try{
                MulticastSocket ms = new MulticastSocket();
                byte[] buf = new byte[256];

                String msg = prod+"_"+qta+"_"+minPrezzo+"_";
                buf = msg.getBytes();

                DatagramPacket dp = new DatagramPacket(buf, buf.length, group, portMUL);
                ms.send(dp);
                ms.close();

            }catch(IOException e){
                e.printStackTrace();
            }
        }

        private void attendiOfferte(){
            try{
                System.out.println("Attendo offerte per un'ora");
                ServerSocket ss = new ServerSocket(portFORN);
                ss.setSoTimeout(60*60*1000);
                while(true){
                    Socket socket = ss.accept();
                    BufferedReader br = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                    String off = br.readLine();
                    String[] splitted = off.split("_");
                    int fornitore = Integer.parseInt(splitted[0]);
                    int prezzo = Integer.parseInt(splitted[1]);
                    System.out.println("Ho ricevuto l'offerta dal fornitore "+fornitore+" del valore di "+prezzo);
                    offerte.put(fornitore, prezzo);
                    socket.close();
                }

            }catch(IOException e){
                valutaMinimo();
                e.printStackTrace();
            }
        }

        private void valutaMinimo(){
            System.out.println("Offerte chiuse. Valuto.");
            try{
                mutex.acquire();
                minPrezzo = Integer.MAX_VALUE;
                for(Integer id : offerte.keySet()){
                    if(offerte.get(id)<minPrezzo){
                        minPrezzo = offerte.get(id);
                        idFornitore = id;
                    }
                }
                mutex.release();

                System.out.println("Valore minimo "+minPrezzo+" dal fornitore "+idFornitore+". Invio al client.");

            }catch(InterruptedException e){
                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args){

        Intermediario in = new Intermediario();
    }
}
