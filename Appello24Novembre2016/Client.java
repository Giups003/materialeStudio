package it.unical.dimes.reti.usermade.Appello24Novembre2016;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.Socket;

public class Client {
    private final static int portTCP=2000, N=3;
    private InetAddress server;
    private String hostname;


    public Client(String hostname) {
        this.hostname = hostname;
        try{
            server = InetAddress.getByName(hostname);
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public void inviaRichiesta(RisorsaRichiesta req){
        System.out.println("Invio "+req.toString());
        try{
            Socket client = new Socket(server, portTCP);
            ObjectOutputStream oos = new ObjectOutputStream(client.getOutputStream());
            oos.writeObject(req);
            System.out.println("Ho inviato la richiesta.");

            BufferedReader br = new BufferedReader(new InputStreamReader(client.getInputStream()));
            String res = br.readLine();
            System.out.println("il server ha risposto con "+res);
            client.close();
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Client c1 = new Client("127.0.3.1");
        RisorsaRichiesta req = new RisorsaRichiesta("tipo 4", "descrizione 4");
        Thread.sleep(3000);
        c1.inviaRichiesta(req);

       /* Client c2 = new Client("127.0.3.1");
        RisorsaRichiesta req2 = new RisorsaRichiesta("tipo 2", "descrizione 2");
        Thread.sleep(1000);
        c2.inviaRichiesta(req2);*/

        /*Client c3 = new Client("127.0.3.1");
        RisorsaRichiesta req3 = new RisorsaRichiesta("tipo 3", "descrizione 3");
        Thread.sleep(1000);
        c3.inviaRichiesta(req3);*/

    }

}
