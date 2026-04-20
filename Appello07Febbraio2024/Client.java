package it.unical.dimes.reti.usermade.Appello07Febbraio2024;

import java.io.*;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class Client {
    private InetAddress ip;
    private final static String host = "127.0.13.2";
    private final static int portTCP=3000;
    private final static int portUDP=4000;
    private final static int submissionTCP=4000;
    private Canzone canzone;


    public Client(){

    }

    public void setCanzone(Canzone canzone) {
        this.canzone = canzone;
    }

    public InetAddress getIp(){
        return ip;
    }

    public void inviaCanzone(Canzone canzone){
        Socket s=null;
        try{
            InetAddress addressServer = InetAddress.getByName(host);
            s = new Socket(addressServer, portTCP);
            System.out.println("Mi sono connesso per inviare una canzone");
            ObjectOutputStream out=new ObjectOutputStream(s.getOutputStream());
            out.writeObject(canzone);
            System.out.println("Ho inviato la canzone: "+canzone.toString());

            BufferedReader in=new BufferedReader(new InputStreamReader(s.getInputStream()));
            String st = in.readLine();

            System.out.println(st);


            s.close();
            System.out.println("Ho chiuso il canale.");
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public void submiss(String keyword){
        Socket s=null;
        try{
            s = new Socket(InetAddress.getByName(host), submissionTCP);
            PrintWriter pw = new PrintWriter(s.getOutputStream(), true);
            pw.println(keyword);
            System.out.println("Ho inviato la richiesta di iscrizione.");

            byte[] buf = new byte[256];
            DatagramSocket ds = new DatagramSocket(portUDP);
            DatagramPacket dp = new DatagramPacket(buf, buf.length);
            ds.receive(dp);
            String response = new String(dp.getData());
            System.out.println(response);
            s.close();

        }catch(IOException e){
            e.printStackTrace();
        }

    }

    public static void main(String[] args) throws InterruptedException {
        Client c = new Client();
        Client c2 = new Client();
        Client c3 = new Client();
        List<String> tag = new ArrayList<>();
        tag.add("b");

        List<String> autori = new ArrayList<>();
        autori.add("c");


        Canzone canz = new Canzone("a", "text", tag, autori);

        c.setCanzone(canz);
        c.inviaCanzone(canz);
        Thread.sleep(7000);
        Canzone canz2 = new Canzone("a", "text", tag, autori);
        c3.setCanzone(canz2);
        c3.inviaCanzone(canz2);

        c2.submiss(autori.getFirst());

        Canzone canz3 = new Canzone("a", "text", tag, autori);
        c3.setCanzone(canz2);
        c3.inviaCanzone(canz2);

    }
}
