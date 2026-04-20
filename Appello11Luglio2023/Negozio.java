package it.unical.dimes.reti.usermade.Appello11Luglio2023;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.ObjectOutputStream;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.net.Socket;
import java.util.Random;

public class Negozio {
    private final static int serverTCP=3000, multicastUDP=5000;
    private final static String multicastAdd="230.0.0.1";

    private String piva, nazione;
    private int idProd;

    private InetAddress serverAdd;

    public Negozio(String host, String piva, String nazione, int id ){
        this.piva=piva;
        this.idProd=id;
        this.nazione=nazione;
        try{
            serverAdd= InetAddress.getByName(host);
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public String getPiva() {
        return piva;
    }

    public int getIdProd() {
        return idProd;
    }

    public String getNazione() {
        return nazione;
    }


    public void inviaOfferta(Richiesta richiesta){
        Socket negozio = null;
        try{
            negozio = new Socket(serverAdd,serverTCP);
            System.out.println("Mi sono connesso al server.");

            ObjectOutputStream out = new ObjectOutputStream(negozio.getOutputStream());
            out.writeObject(richiesta);
            System.out.println("Ho inviato la richiesta: (prod: "+richiesta.getCodProd()+", prezzo: "+richiesta.getPrezzo()+", quantità: "+richiesta.getQta()+")");

            negozio.close();
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public void cancellaOfferta(Richiesta richiesta){
        richiesta.setQta(0);

        Socket negozio = null;
        try{
            negozio = new Socket(serverAdd,serverTCP);
            System.out.println("Mi sono connesso al server per cancellare un'offerta.");

            ObjectOutputStream out = new ObjectOutputStream(negozio.getOutputStream());
            out.writeObject(richiesta);
            System.out.println("Ho cancellato l'offerta (prod: "+richiesta.getCodProd()+", prezzo: "+richiesta.getPrezzo()+", quantità: "+richiesta.getQta()+")");
            BufferedReader in = new BufferedReader(new InputStreamReader(negozio.getInputStream()));
            String res = in.readLine();
            System.out.println(res);

            negozio.close();
        }catch(IOException e){
            e.printStackTrace();
        }


    }

    public void attendiMulticast(){
        MulticastSocket multicast = null;
        try{
            multicast= new MulticastSocket(multicastUDP);
            InetAddress group = InetAddress.getByName(multicastAdd);
            multicast.joinGroup(group);

            System.out.println("Mi sono unito al gruppo multicast.");

            byte[] buf = new byte[256];
            DatagramPacket dp = new DatagramPacket(buf, buf.length);
            multicast.receive(dp);

            String off = new String(dp.getData());

            String[] splitted = off.split("_");
            int ID = Integer.parseInt(splitted[0]);
            int prezzo = Integer.parseInt(splitted[1]);
            String iva = splitted[2];
            String naz = splitted[3];

            double choice=Math.random();
            if(choice>0.5 && naz.equals(nazione) && ID==idProd){
                System.out.println("Ho scelto di fare una nuova offerta.");
                Random rand = new Random();
                Richiesta newOff = new Richiesta(piva, nazione, idProd,rand.nextInt(prezzo)+1, rand.nextInt()+1);
                inviaOfferta(newOff);
            }else System.out.println("Ho ricevuto la notifica ma non voglio fare offerte nuove.");


        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public static void main(String[] args) throws InterruptedException{
        Negozio n1 = new Negozio("127.0.4.1", "piva1", "IT", 1);
        Richiesta r1 = new Richiesta(n1.getPiva(), n1.getNazione(), n1.getIdProd(), 130, 4);
        n1.inviaOfferta(r1);

        Thread.sleep(10000);

        Negozio n2 = new Negozio("127.0.4.1", "piva2", "IT", 2);
        Richiesta r2 = new Richiesta(n2.getPiva(), n2.getNazione(), n2.getIdProd(), 100, 4);
        n1.inviaOfferta(r2);
        n2.inviaOfferta(r2);

        n1.attendiMulticast();
        n2.cancellaOfferta(r2);
        n2.attendiMulticast();
    }

}
