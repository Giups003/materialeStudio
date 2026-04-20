package it.unical.dimes.reti.usermade.Appello19Giugno2023;

import java.io.*;
import java.net.InetAddress;
import java.net.Socket;
import java.util.LinkedList;

public class Azienda {
    private final static int portTCP=3000;

    private Sondaggio sondaggio;
    private String server;
    private InetAddress serverAdd;

    public Azienda(Sondaggio s, String server) {
        sondaggio = s;
        this.server = server;
        try{
            serverAdd = InetAddress.getByName(server);
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public void inviaSondaggio(){
        System.out.println("Sto inviando il sondaggio con ID: " + sondaggio.getId());
        Socket azienda = null;
        try{
            azienda = new Socket(serverAdd, portTCP);
            System.out.println("Ho instaurato la connessione col sever.");
            ObjectOutputStream out = new ObjectOutputStream(azienda.getOutputStream());
            out.writeObject(sondaggio);

            System.out.println("Ho inviato il sondaggio");

            //attende i risultati allo scadere del sondaggio
            BufferedReader in = new BufferedReader(new InputStreamReader(azienda.getInputStream()));
            String res = in.readLine();
            while(res!=null){
                String[] splitted = res.split("_");
                String si = splitted[0];
                String no = splitted[1];
                System.out.println("Ho ricevuto "+si+" si e "+no+" no.");
                res = in.readLine();
            }
            azienda.close();

        }catch (IOException e){
            e.printStackTrace();
        }
    }

    public static void main(String[] args){
        LinkedList<String> domande = new LinkedList<>();
        domande.add("vuoi ritirarti?");
        domande.add("Ti va della pizza?");
        domande.add("No?");
        Sondaggio s = new Sondaggio(1, "prova1", domande);
        Azienda a = new Azienda(s, "127.0.4.1");
        a.inviaSondaggio();
    }

}
