package it.unical.dimes.reti.usermade.Appello18Marzo2021;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.Socket;

public class Client {

    private final static int portTCP=1111;
    private static String host;
    private InetAddress ip;


    public Client(String host) {
        this.host = host;
        try{
            ip = InetAddress.getByName(host);
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public void inviaRichiesta(String req){
        Socket client = null;

        try{
            client = new Socket(ip, portTCP);
            PrintWriter out = new PrintWriter(client.getOutputStream(), true);
            out.println(req);
            System.out.println("Mi sono connesso al server e ho inviato la richiesta: "+req);

            System.out.println("Resto in attesa di risposte.");

            BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
            String msg = in.readLine();
            System.out.println("Il server ha risposto con "+msg+". Posso chiudere il canale");
            client.close();

        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        Client client = new Client("127.0.2.1");
        String req = "Smartphone_3_140";
        client.inviaRichiesta(req);
    }

}
