package it.unical.dimes.reti.usermade.Appello14Giugno2022;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.net.Socket;

public class Utente {

    private String hostname, CV, candidatura;
    private InetAddress serverAdd, group;

    private final static int portTCP=4000, portMulticast=6000;
    private final static String multicast = "230.0.0.1";

    public Utente(String host, String cv){
        this.hostname = host;
        this.CV = cv;

        try{
            serverAdd = InetAddress.getByName(hostname);
            group = InetAddress.getByName(multicast);
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public void attendiOfferte(){
        System.out.println("Mi metto in attesa di offerte.");

        try{
            MulticastSocket multicastSocket = new MulticastSocket(portMulticast);
            multicastSocket.joinGroup(group);

            byte[] buf = new byte[256];
            DatagramPacket dp = new DatagramPacket(buf, buf.length);

            multicastSocket.receive(dp);
            String[] res = new String(dp.getData()).split("_");
            int ID = Integer.parseInt(res[0]);
            String settore = res[1];
            String ruolo = res[2];
            String tipo = res[3];

            System.out.println("Ho ricevuto l'offerta: "+ID);

            candidatura = ID+"_"+CV;
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public void inviaCandidatura(){
       if(candidatura!=null){
           try{
               Socket client = new Socket(serverAdd, portTCP);
               System.out.println("Mi sono connesso al server e invio la candidatura "+candidatura);
               PrintWriter pw = new PrintWriter(client.getOutputStream(), true);
               pw.println(candidatura);

               BufferedReader br = new BufferedReader(new InputStreamReader(client.getInputStream()));
               String res = br.readLine();
               System.out.println("Il server ha risposto con: "+res+". Chiudo il canale.");
               client.close();

           }catch(IOException e){
               e.printStackTrace();
           }
       }else{
           System.out.println("Nessuna candidatura disponibile.");
       }
    }

    public static void main(String[] args){
        Utente u = new Utente("127.0.3.1", "www.cv.com");
        u.attendiOfferte();
        u.inviaCandidatura();
    }

}
