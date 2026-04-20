package it.unical.dimes.reti.usermade.Appello20Gennaio2021;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.Socket;

public class Client {
    private final static int portTCP=3000;
    private InetAddress serverAddress;
    private String ip;

    public Client(String ip) {
        this.ip = ip;
        try{
            serverAddress = InetAddress.getByName(ip);
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public void richiediInfo(int id){
        Socket client = null;
        try{
            client = new Socket(serverAddress, portTCP);
            System.out.println("Mi sono connesso al server e richiedo info sul sensore con id "+id);

            String msg = "ID_"+id;
            PrintWriter pw = new PrintWriter(client.getOutputStream(), true);
            pw.println(msg);

            System.out.println("Ho inviato la richiesta.");

            ObjectInputStream ois = new ObjectInputStream(client.getInputStream());
            Misura m = (Misura) ois.readObject();

            System.out.println("Ho ricevuto: "+m.toString());

        }catch(IOException e){
            e.printStackTrace();
        }catch(ClassNotFoundException e){
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        Client client = new Client("127.0.3.1");
        client.richiediInfo(2);
    }
}
