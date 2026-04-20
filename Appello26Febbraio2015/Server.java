package it.unical.dimes.reti.usermade.Appello26Febbraio2015;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.Socket;

public class Server  {
    private int C;
    private int port;
    private String address;

    public Server(String address, int port){
        this.address = address;
        this.port = port;
    }

    public void run(){
        DatagramSocket socket = null;
        try{
            socket = new DatagramSocket(port); //è in attesa su port
            byte[] buf = new byte[256];
            DatagramPacket packet = new DatagramPacket(buf, buf.length);
            socket.receive(packet);
            String msg = new String(packet.getData());
            String[] splitted = msg.split("-");

            String clientIP = splitted[0];
            int clientPort = Integer.parseInt(splitted[1]);
            int A = Integer.parseInt(splitted[2]);
            int B = Integer.parseInt(splitted[3]);

            this.C = A+B;

            Risposta response = new Risposta(C);

            //invia direttamente al client
            Socket sClient = new Socket(clientIP, clientPort);
            ObjectOutputStream out = new ObjectOutputStream(sClient.getOutputStream());
            out.writeObject(response);

            sClient.close();

        }catch(IOException e){
            e.printStackTrace();
        }

    }
}
