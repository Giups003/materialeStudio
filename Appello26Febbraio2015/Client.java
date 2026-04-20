package it.unical.dimes.reti.usermade.Appello26Febbraio2015;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Random;

public class Client {
    private String hostIP = "broker.unical.it";
    private int hostPort = 2000;

    private String hostName;
    private int port;

    public Client(String host, int port){
        this.hostName = host;
        this.port = port;
    }

    public void run(){
        int A = scegliNumero();
        int B = scegliNumero();

        Socket socket=null;
        ServerSocket serverSocket=null;
        try{
            socket = new Socket(hostIP, hostPort);
            Richiesta req = new Richiesta(hostName, port, A, B);
            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            out.writeObject(req);

            socket.close();

            //si mette in attesa di ricevere le risposte
            serverSocket = new ServerSocket(port);
            while(true){
                Socket s = serverSocket.accept();
                ObjectInputStream in = new ObjectInputStream(s.getInputStream());
                Risposta resp = (Risposta) in.readObject();
            }
        }catch(IOException e){
            e.printStackTrace();
        }catch(ClassNotFoundException e){
            e.printStackTrace();
        }
    }

    private int scegliNumero(){
        Random rand = new Random();
        return rand.nextInt();
    }

}
