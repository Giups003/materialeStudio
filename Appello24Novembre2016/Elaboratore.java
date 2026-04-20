package it.unical.dimes.reti.usermade.Appello24Novembre2016;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.Socket;

public class Elaboratore {
    private String hostname;
    private InetAddress server;
    private final static int portTCP=3000;
    private RisorsaOfferta off;
    private final static int M=5;

    public Elaboratore(String hostname, RisorsaOfferta off) {
        this.hostname = hostname;
        this.off = off;
        try{
            server = InetAddress.getByName(hostname);
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public void inviaOfferta(){
        try{
            Socket client = new Socket(server, portTCP);
            System.out.println("Mi sono connesso al gestore per inviare la risorsa: "+off.toString());
            ObjectOutputStream oos = new ObjectOutputStream(client.getOutputStream());
            oos.writeObject(off);
            System.out.println("Ho inviato la risorsa. Chiudo il canale.");
            client.close();

        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public static void main(String[] args){
        for(int i=1; i<=M ; i++){
            String nome = "nome "+i;
            String tipo = "tipo "+i;
            String des = "descrizione "+i;
            RisorsaOfferta off = new RisorsaOfferta(nome, tipo, des);
            Elaboratore e = new Elaboratore("127.0.3.1", off);
            e.inviaOfferta();
        }
    }
}
