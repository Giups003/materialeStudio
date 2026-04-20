package it.unical.dimes.reti.usermade.Appello11Novembre2022;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.net.Socket;

public class Client {
    private static final int portTCP=1111, portMULT=4000;
    private static final String multicastIP="230.0.0.1";

    private InetAddress server, group;
    private String calcolo;

    public Client(String host, String calcolo) {
        this.calcolo = calcolo;
        try{
            server = InetAddress.getByName(host);
            group = InetAddress.getByName(multicastIP);

        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public void joinBroadcast(){
        try{
            MulticastSocket socket = new MulticastSocket(portMULT);
            socket.joinGroup(group);
            System.out.println("Mi sono unito al gruppo broadcast.");

            byte[] buf = new byte[256];
            DatagramPacket dp = new DatagramPacket(buf, buf.length);
            socket.receive(dp);
            String msg = new String(dp.getData());
            System.out.println("Ho ricevuto "+msg+" dal gruppo broadcast.");
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public void inviaCalcolo(){
        try{
            Socket client = new Socket(server, portTCP);
            System.out.println("Mi sono connesso al server.");
            PrintWriter pw = new PrintWriter(client.getOutputStream(), true);
            pw.println(calcolo);

            System.out.println("Ho inviato il calcolo.");

            BufferedReader br = new BufferedReader(new InputStreamReader(client.getInputStream()));
            String res = br.readLine();

            System.out.println("Il server ha risposto con "+res);
            client.close();
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        Client c1 = new Client("127.0.3.1", "calc1#4#3#4");
        c1.joinBroadcast();
        c1.inviaCalcolo();
    }
}
