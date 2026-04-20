package it.unical.dimes.reti.usermade.Appello11Novembre2022;

import javax.print.attribute.HashDocAttributeSet;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.*;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Semaphore;

public class Server {
    private final static int portMUL=4000, portTCP=1111;
    private final static String multicastIP="230.0.0.1";

    private Map<InetAddress, Integer> calcoli; //<Ip client, #calcoli effettuati>

    private static double SOMMA=0, MEDIA=0;

    private Semaphore mutex= new Semaphore(1);
    private InetAddress group;

    public Server(){
        try{
            group = InetAddress.getByName(multicastIP);
            calcoli = Collections.synchronizedMap(new HashMap<>());
            init();
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    private void init(){

        new BroadcastHandler().start();
        try{
            ServerSocket server = new ServerSocket(portTCP);
            while(true){
                Socket client = server.accept();
                new ClientHandler(client).start();
            }
        }catch(IOException e){
            e.printStackTrace();
        }

    }

    class BroadcastHandler extends Thread{

        public BroadcastHandler(){
            System.out.println("BroadcastHandler avviato.");
        }

        public void run(){
            try{
                MulticastSocket mul = new MulticastSocket();

                while(true){
                    byte[] buf = new byte[256];
                    mutex.acquire();
                    String res = "X tot: "+SOMMA+",Y tot: "+MEDIA;
                    buf = res.getBytes();
                    mutex.release();

                    DatagramPacket dp = new DatagramPacket(buf, buf.length, group, portMUL);
                    mul.send(dp);
                    System.out.println("Ho inviato il messaggio "+res+" al gruppo multicast.");
                    Thread.sleep(1000*20); //timeout per 10 minuti 1000*60*10
                }
            }catch(IOException e){
                e.printStackTrace();
            }catch(InterruptedException e){
                e.printStackTrace();
            }
        }
    }

    class ClientHandler extends Thread{
        private int count=0;
        private double sum=0, mean=0;
        private Socket client;

        public ClientHandler(Socket client){
            this.client = client;
            System.out.println("CLientHandler avviato.");
        }


        public void run(){
            try{

                    BufferedReader br = new BufferedReader(new InputStreamReader(client.getInputStream()));
                    String msg = br.readLine();

                    InetAddress cl = client.getInetAddress();
                    String res;
                    if(calcoli.containsKey(cl) && calcoli.get(cl)>20){
                        System.out.println("Raggiunto numero massimo di calcoli disponibile.");
                        res = "<-1,-1>";
                    }else {
                        String[] splitted = msg.split("#");
                        int i = 0;
                        String title = splitted[i];

                        for(i=1; i<splitted.length; i++) {
                            String calc = splitted[i];
                            int x = Integer.parseInt(calc);
                            count++;
                            sum += x;
                        }
                        mean = sum / count;
                        mutex.acquire();
                        SOMMA += sum;
                        MEDIA += mean;
                        mutex.release();

                        if (!calcoli.containsKey(cl)) {
                            System.out.println("Primo calcolo con " + cl.toString());
                            calcoli.put(cl, 1);
                        } else {
                            System.out.println("Cliente già esistente. Aggiorno.");
                            int number = calcoli.get(cl);
                            number++;
                            calcoli.put(cl, number);
                        }

                        res = "< "+sum+", "+mean+">";
                    }
                    PrintWriter pw = new PrintWriter(client.getOutputStream(), true);
                    pw.println(res);
                    System.out.println("Ho inviato la risposta al client.");
                    client.close();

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
