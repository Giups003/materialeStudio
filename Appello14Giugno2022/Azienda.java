package it.unical.dimes.reti.usermade.Appello14Giugno2022;

import java.io.*;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

public class Azienda {

    private String serverHost;
    private InetAddress serverAdd;
    private final static int portSERVER=3000, portTCP=5000;

    private ServerSocket azienda;
    private Socket socket;


    public Azienda(String host){

        this.serverHost=host;
        try{
            serverAdd = InetAddress.getByName(serverHost);
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public void inviaOfferta(Offerta offerta){
        System.out.println("Sto inviando l'offerta: "+offerta.toString());
        try{
            socket = new Socket(serverAdd, portSERVER);
            ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
            oos.writeObject(offerta);
            System.out.println("Ho inviato l'offerta.");

            BufferedReader br = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            String res = br.readLine();
            System.out.println("Il server ha risposto con ID: "+res+". Chiudo la connessione e resto in attesa di proposte sulla porta 5000.");
            socket.close();
            attendiRisposte();
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    private void attendiRisposte(){
        try{
            System.out.println("Attendo risposte.");
            azienda = new ServerSocket(portTCP);

            while(true){
                Socket client = azienda.accept();

                BufferedReader br = new BufferedReader(new InputStreamReader(client.getInputStream()));
                String res = br.readLine();
                System.out.println("Ho ricevuto la candidatura: "+res);
                client.close();
            }
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public static void main(String[] args){
        Azienda a = new Azienda("127.0.3.1"); //hostname= "job.unical.it"
        Offerta o1 = new Offerta("S1", "determinato", "full-time", 5000); //fussi
        a.inviaOfferta(o1);
    }

}
