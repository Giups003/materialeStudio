package it.unical.dimes.reti.usermade.AppelloMaggio2020;

import java.io.*;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.Socket;

public class Client {

    private final static int portTCP=3000;
    private final static int portUDP=4000;

    private static InetAddress server;
    private int idProd;
    private int importoOfferta;

    public Client(String host, int idProd, int importoOfferta){
        this.idProd = idProd;
        this.importoOfferta = importoOfferta;
        try{
            server = InetAddress.getByName(host);
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public void inviaOfferta(){
        Socket client;
        try{
            client = new Socket(server, portTCP);
            System.out.println("Sto inviando l'offerta.");
            String msg = idProd+"_"+importoOfferta;
            PrintWriter out = new PrintWriter(client.getOutputStream(), true);
            out.println(msg);
            System.out.println("Ho inviato l'offerta.");


            BufferedReader br = new BufferedReader(new InputStreamReader(client.getInputStream()));
            String res = br.readLine();
            if(res.equals("OK")){
                System.out.println("Il server ha accettato l'offerta.");
                client.close();
                attendiRisultati();
            }else if(res.equals("TROPPO BASSA")){
                System.out.println("L'offerta è troppo bassa.");
                client.close();
            }else if(res.equals("SCADUTA")){
                System.out.println("L'asta è scaduta.");
                client.close();
            }else client.close();
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    private void attendiRisultati(){
        DatagramSocket ds;
        try{
            ds = new DatagramSocket();
            byte[] buf = new byte[256];
            DatagramPacket dp = new DatagramPacket(buf, buf.length);
            ds.receive(dp);
            String res = new String(dp.getData());
            String[] splitted = res.split("_");

            String win = splitted[0];

            if(win.equals("VINCITORE")){
                System.out.println("Ho vinto.");
            }else{
                System.out.println("Non ho vinto.");
            }
            ds.close();

        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public static void main(String[] args) throws InterruptedException{
       /* Prodotto p1 = new Prodotto(1, 200, 14);
        Offerta o1 = new Offerta(p1, 300);
        Client c1 = new Client("127.0.5.1", p1.getID(), o1.getOfferta());
        o1.setClient(c1);
        c1.inviaOfferta();

        Thread.sleep(1000);

        Prodotto p2 = new Prodotto(1, 200, 14);
        Offerta o2= new Offerta(p1, 400);
        Client c2 = new Client("127.0.0.1", p2.getID(), o2.getOfferta());
        o2.setClient(c2);
        c2.inviaOfferta();

        Thread.sleep(1000);*/

        Prodotto p3 = new Prodotto(1, 200, 14);
        Offerta o3 = new Offerta(p3, 100);
        Client c3 = new Client("127.0.0.1", p3.getID(), o3.getOfferta());
        o3.setClient(c3);
        c3.inviaOfferta();

    }

}
