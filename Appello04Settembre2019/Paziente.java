package it.unical.dimes.reti.usermade.Appello04Settembre2019;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.Socket;

public class Paziente {
    private final static int prenotazioneTCP=3000;
    private final static int annullamentoTCP=4000;

    private static InetAddress serverAddress;
    private static Socket client;
    private static DatagramSocket ds;

    private int numPrenotazione=-1;
    private int idEsame;

    public Paziente(String hostname, int id){
        this.idEsame=id;
        try{
            serverAddress = InetAddress.getByName(hostname);
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public void prenotaEsame(){
        try {
            System.out.println("Prenoto l'esame con id: " + idEsame);
            client = new Socket(serverAddress, prenotazioneTCP);
            PrintWriter out = new PrintWriter(client.getOutputStream(), true);
            out.println(idEsame);

            System.out.println("Ho inviato la richiesta di prenotazione...");

            BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
            String res = in.readLine();
            if (!res.equals("service not available") && !res.equals("posti occupati: vai in coda.")) {
                String[] splitted = res.split("-");
                numPrenotazione = Integer.parseInt(splitted[1]);
                System.out.println("Ho ricevuto la conferma con id di prenotazione: "+numPrenotazione);
                client.close();
            } else if (res.equals("posti occupati: vai in coda."))
                inCoda();
            else if(res.equals("service not available")) client.close();
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    private void inCoda(){
        try{
            client.setSoTimeout(60*1000);
            System.out.println("Sono in coda");
            BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
            String res = in.readLine();
            String[] splitted = res.split("-");
            numPrenotazione = Integer.parseInt(splitted[1]);
            System.out.println("Ho ricevuto la conferma con id di prenotazione: "+numPrenotazione);
            client.close();
        }catch(IOException e){
            System.out.println("Timeout di coda.");
            e.printStackTrace();
        }
    }

    public void cancellaPrenotazione(){
        if(numPrenotazione==-1){
            System.out.println("Impossibile cancellare la prenotazione: inesistente.");
        }else{
            try{
                Socket socket = new Socket(serverAddress, annullamentoTCP);
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                String annullamento = numPrenotazione+"-"+idEsame;
                out.println(annullamento);

                System.out.println("Ho inviato la richiesta di annullamento con parametri: ("+annullamento+")");
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                String res = in.readLine();
                System.out.println("Risposta dal server: "+res);

                socket.close();

            }catch(IOException e){
                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args){
        Paziente p = new Paziente("127.0.4.1", 1);
        p.prenotaEsame();
    }
}
