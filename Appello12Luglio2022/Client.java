package it.unical.dimes.reti.usermade.Appello12Luglio2022;

import java.io.*;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.net.Socket;
import java.util.Random;

public class Client {
    private String hostname;
    private final static int portReso=5000, potrMulticast=3000;
    private final static String mulIp="230.0.0.1";
    private Richiesta req=null;
    private int port;
    private int idOrdine=0;
    private double importoTot=0;

    private InetAddress server, group;

    public Client(String hostname) {
        this.hostname = hostname;
        try{
            server= InetAddress.getByName(hostname);
            group = InetAddress.getByName(mulIp);
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public void attendiOfferte(){
        MulticastSocket socket;
        try{
            socket = new MulticastSocket(potrMulticast);
            byte[] buf = new byte[256];
            DatagramPacket dp = new DatagramPacket(buf, buf.length);
            socket.joinGroup(group);
            System.out.println("Mi sono unito al multicast e attendo offerte.");

            socket.receive(dp);
            String msg = new String(dp.getData());
            System.out.println("Ho ricevuto l'offerta "+msg);
            String[] splitted = msg.split("_");
            port= Integer.parseInt(splitted[0]);
            int idProd= Integer.parseInt(splitted[1]);
            double prezzo= Double.parseDouble(splitted[2]);
            int numPezzi= Integer.parseInt(splitted[3]);
            Random rand = new Random();
            int num= rand.nextInt(numPezzi)+1;
            req = new Richiesta(idProd, num);

        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public void inviaRichiesta(){
        if(req==null){
            System.out.println("Nessuna richiesta elaborata.");
        }else{
            System.out.println("Richiesta elaborata.");
            try{
                Socket client = new Socket(server, port);
                System.out.println("Invio la richiesta al server");
                ObjectOutputStream oos = new ObjectOutputStream(client.getOutputStream());
                oos.writeObject(req);

                BufferedReader br = new BufferedReader(new InputStreamReader(client.getInputStream()));
                String[] msg = br.readLine().split("_");
                idOrdine = Integer.parseInt(msg[0]);
                importoTot = Double.parseDouble(msg[1]);
                System.out.println("Ho ricevuto risposta con id ordine: "+idOrdine+" e importo totale "+importoTot);

            }catch (IOException e){
                e.printStackTrace();
            }
        }
    }

    public void chiediReso(){
        if(req==null || idOrdine==0){
            System.out.println("Nessun ordine per cui chiedere il reso.");
        }else{
            try{
                Socket client = new Socket(server, portReso);
                String reso = ""+idOrdine;
                PrintWriter pw = new PrintWriter(client.getOutputStream(), true);
                pw.println(reso);
                System.out.println("Ho inviato la richiesta di reso per l'ordine "+idOrdine);

                BufferedReader br = new BufferedReader(new InputStreamReader(client.getInputStream()));
                String res = br.readLine();
                System.out.println("Ho ricevuto risposta "+res);
            }catch(IOException e){
                e.printStackTrace();
            }
        }

    }

    public static void main(String[] args) throws InterruptedException{
        Client client = new Client("127.0.2.1");
        client.attendiOfferte();
        Thread.sleep(5000);
        client.inviaRichiesta();
        Thread.sleep(5000);
        client.chiediReso();
    }
}
