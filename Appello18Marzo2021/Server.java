package it.unical.dimes.reti.usermade.Appello18Marzo2021;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

public class Server {
    private final static int portClient=1111, portNegTCP=2222, portUDP=3333;
    private HashMap<Integer, InetAddress> listaNegozi; //<idNeg, ip>
    private Map<Integer, Integer> totNegozi; //<idNeg, venditeTot>


    public Server(HashMap<Integer, InetAddress> listaNegozi) {
        this.listaNegozi = listaNegozi;
        this.totNegozi = Collections.synchronizedMap(new HashMap<>());
        init();

    }

    private void init() {
        ServerSocket serverSocket = null;
        try{
            serverSocket = new ServerSocket(portClient);
            while(true){
                Socket client = serverSocket.accept();
                client.setSoTimeout(10*1000); //ogni 24 ore il canale si chiude
                new ClientHandler(client).start();
            }
        }catch(IOException e){
            inviaDatiAiNegozi();
            e.printStackTrace();
        }
    }

    private void inviaDatiAiNegozi(){
        System.out.println("sono passate 24 ore. Invio i dati.");

        try{
            for(Integer id : listaNegozi.keySet()){
                if(totNegozi.containsKey(id)){
                    System.out.println("Totale per "+id+": "+totNegozi.get(id));
                    DatagramSocket ds = new DatagramSocket();
                    byte[] buf = new byte[256];
                    String msg = ""+totNegozi.get(id);
                    buf = msg.getBytes();

                    DatagramPacket dp = new DatagramPacket(buf, buf.length, listaNegozi.get(id), portUDP);
                    ds.send(dp);

                    System.out.println("Ho inviato il totale a "+id);
                    ds.close();
                }

            }
        }catch(IOException e) {
            e.printStackTrace();
        }
    }

    class ClientHandler extends Thread{
        private Socket client;
        private int currPrice;
        private LinkedList<String> prezzi;

        public ClientHandler(Socket client) {
            this.client = client;
            this.prezzi = new LinkedList<>();
        }

        public void run(){
            try{
                System.out.println("ClientHandler avviato.");
                BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
                String res = in.readLine();
                String[] msg = res.split("_");
                String idProd = (msg[0]);
                Integer qtaProd = Integer.parseInt(msg[1]);
                currPrice = Integer.parseInt(msg[2]);

                System.out.println("Ho ricevuto una richiesta "+res);

                for(InetAddress ip : listaNegozi.values()){
                    Socket socket = new Socket(ip, portNegTCP);
                    PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                    out.println(res);
                    System.out.println("Ho inviato al negozio "+ip+" la richiesta.");

                    BufferedReader br = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                    String res2 = br.readLine();
                    String[] response = res2.split("_");
                    Integer idNeg = Integer.parseInt(response[0]);
                    Integer newPrice = Integer.parseInt(response[1]);


                    if(newPrice<currPrice){
                        System.out.println("Offerta inferiore rispetto al prezzo corrente ("+currPrice+","+newPrice+")");

                        prezzi.add(res2);
                    }else{
                        System.out.println("Offerta superiore rispetto al prezzo corrente ("+currPrice+","+newPrice+")");

                    }

                    socket.close();
                    System.out.println("invio la risposta al client.");
                }

                System.out.println("Offerte terminate.");

                PrintWriter pw = new PrintWriter(client.getOutputStream(), true);
                if(prezzi.isEmpty()){
                    String mess = "Nessuna offerta è arrivata.";
                    System.out.println(mess);
                    pw.println(mess);
                }else{
                    String min = trovaMin(prezzi);
                    System.out.println("Offerta minima: "+min);
                    Integer minNeg = Integer.parseInt(min.split("_")[0]);
                    Integer minPrice = Integer.parseInt(min.split("_")[1]);
                    pw.println(min);
                    if(!totNegozi.containsKey(minNeg)){
                        totNegozi.put(minNeg, qtaProd*minPrice);
                    }else{
                        int tot = totNegozi.get(minNeg);
                        tot += qtaProd*minPrice;
                        totNegozi.put(minNeg, tot);
                    }
                }
                System.out.println("Risposta inviata al client. ");


            }catch(IOException e){
                e.printStackTrace();
            }
        }
    }

    private String trovaMin(LinkedList<String> prez){
        String res = null;
        int min=Integer.MAX_VALUE;

        for(String s : prez){
            String[] splitted = s.split("_");
            Integer price = Integer.parseInt(splitted[1]);
            if(price<min){
                min=price;
                res=s;
            }
        }

        return res;
    }

    public static void main(String[] args){
        HashMap<Integer, InetAddress> lista = new HashMap<>();
        try{
            lista.put(1, InetAddress.getByName("127.0.3.1"));
           // lista.put(2, InetAddress.getByName("127.0.5.1"));

        }catch(IOException e){
            e.printStackTrace();
        }
        Server server = new Server(lista);
    }

}
