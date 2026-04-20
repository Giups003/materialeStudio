package it.unical.dimes.reti.usermade.Appello11Luglio2023;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.Socket;

public class Client {

    private final static int serverTCP=4000, serverUDP=6000;

    private InetAddress serverAdd;

    public Client(String host){
        try{
            serverAdd = InetAddress.getByName(host);
        }catch (IOException e){
            e.printStackTrace();
        }
    }

    public void ricerca(int id, String nazione, boolean abbonato){
        Socket client = null;
        try{
            client = new Socket(serverAdd, serverTCP);
            System.out.println("Mi sono connesso sul server per cercare il prodotto "+id+" della nazione "+nazione+" e voglio abbonarmi "+abbonato);

            String msg = id+"_"+nazione+"_"+abbonato;

            PrintWriter pw = new PrintWriter(client.getOutputStream(), true);
            pw.println(msg);
            System.out.println("Ho inviato il messaggio: "+msg);

            BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
            String res = in.readLine();
            if(res.equals("")){
                System.out.println("Non esiste alcuna offerta disponibile.");
            }else{
                System.out.println("Offerta "+res);
            }

            System.out.println("Chiudo il canale.");
            client.close();

            if(abbonato) abbonati();

        }catch(IOException e){
            e.printStackTrace();
        }

    }

    private void abbonati(){
        System.out.println("Mi sono abbonato.");
        DatagramSocket socket = null;
        try{
            socket = new DatagramSocket(serverUDP);
            byte[] buf = new byte[256];
            DatagramPacket dp = new DatagramPacket(buf, buf.length);

            socket.receive(dp);
            String res = new String(dp.getData());

            System.out.println("Ho ricevuto l'offerta: "+ res);

        }catch(IOException e){
            e.printStackTrace();
        }

    }

    public static void main(String[] args){
        Client client = new Client("127.0.4.1");
        client.ricerca(1, "IT", true);


    }
}
