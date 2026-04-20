package it.unical.dimes.reti.usermade.Appello10Febbraio2021;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.ObjectOutputStream;
import java.net.*;
import java.util.Date;

public class Agente {
    private final static int portTCP=3000, portUDP=4000, portMulticast=6000;
    private final static String mulIP="230.0.0.1";
    private int idAgente;

    private final static int OK=1, CLIENT_NOT_FOUND=0, PRODUCT_NOT_FOUND=-1;

    private String hostname;
    private InetAddress server, group;

    public Agente(String hostname, int id) {
        idAgente=id;
        this.hostname = hostname;
        try{
            server = InetAddress.getByName(hostname);
            group = InetAddress.getByName(mulIP);
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public void inviaOrdine(int idProd, int qta){
        Ordine ordine= new Ordine(idAgente, qta, idProd);

        System.out.println("Ordine creato: "+ordine.toString());

        try{
            Socket client = new Socket(server, portTCP);
            ObjectOutputStream oos = new ObjectOutputStream(client.getOutputStream());
            oos.writeObject(ordine);

            System.out.println("Ordine inviato.");

            BufferedReader br = new BufferedReader(new InputStreamReader(client.getInputStream()));
            String[] res = br.readLine().split("_");


            Integer resInt = Integer.parseInt(res[1]);
            if(resInt == 1){
                System.out.println("Ordine aggiunto.");
            }else if(resInt == 0){
                System.out.println("Client not found.");
            }else if(resInt == -1){
                System.out.println("Product not found.");
            }
            client.close();

        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public void joinMulticast(){
        System.out.println("Mi sono unito al gruppo multicast.");
        try {
            MulticastSocket ms = new MulticastSocket(portMulticast);

            ms.joinGroup(group);
            while (true) {
                byte[] buf = new byte[256];
                DatagramPacket packet = new DatagramPacket(buf, buf.length);
                ms.receive(packet);
                String msg = new String(packet.getData());
                System.out.println("Ho ricevuto: "+msg+" dal gruppo multicast.");
            }
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public void checkOrders(String start, String end){
        try {
            DatagramSocket client = new DatagramSocket();

            byte[] buf = new byte[256];
            String msg = idAgente + "_" + start + "_" + end;

            buf = msg.getBytes();

            DatagramPacket dp = new DatagramPacket(buf, buf.length, server, portUDP);
            client.send(dp);

            System.out.println("Ho inviato la richiesta al server.");
            byte[] buf2 = new byte[256];
            DatagramPacket dp2 = new DatagramPacket(buf2, buf2.length);

            client.receive(dp2);

            String res = new String(dp2.getData());

            System.out.println("Ho ricevuto: "+res+" dal server.");

        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        Agente a = new Agente("127.0.3.1", 3);
        a.inviaOrdine(1, 2);



        Date d1 = new Date();
        Date d2 = new Date(2025, 01, 12);
        //a.checkOrders(d1.toString(), d2.toString());

        a.joinMulticast();
    }
}
