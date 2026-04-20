package it.unical.dimes.reti.usermade.Appello29Gennaio2016;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.Socket;

public class Client {
    private final static int portTCP=1111;
    private InetAddress server;

    public Client(String host){
        try{
            server = InetAddress.getByName(host);
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public void inviaRichiesta(int idProd, int qta){
        String msg = idProd+"_"+qta;

        try{
            Socket client = new Socket(server, portTCP);
            System.out.println("Mi sono connesso al server per inviare la richiesta di acquisto per il prodotto "+idProd+" con quantità "+qta);
            PrintWriter pw = new PrintWriter(client.getOutputStream(), true);
            pw.println(msg);

            System.out.println("Richiesta inviata. Attendo la risposta.");

            BufferedReader br = new BufferedReader(new InputStreamReader(client.getInputStream()));
            String res = br.readLine();
            System.out.println("Il server ha risposto con "+res);

        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public static void main(String[] args){
        Client c1 = new Client("127.0.3.1");
        c1.inviaRichiesta(2, 4);
    }
}
