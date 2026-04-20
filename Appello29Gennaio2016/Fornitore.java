package it.unical.dimes.reti.usermade.Appello29Gennaio2016;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.*;
import java.util.Random;

public class Fornitore {
    private final static int portTCP=2222, portMUL=2222;
    private final static String groupIP="230.0.0.1";
    private InetAddress group, server;

    private int id;
    private String serverIP;

    private int prezzo;

    public Fornitore(String host, int id){
        this.id=id;
        this.serverIP = host;
        try{
            server = InetAddress.getByName(serverIP);
            group = InetAddress.getByName(groupIP);
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public void joinMulticast(){
        try{

            MulticastSocket ms = new MulticastSocket(portMUL);
            ms.joinGroup(group);
            System.out.println("Mi sono iscritto al gruppo multicast.");

            while(true){
                byte[] buf = new byte[256];
                DatagramPacket dp = new DatagramPacket(buf, buf.length);

                ms.receive(dp);

                String res = new String(dp.getData());
                String[] splitted = res.split("_");

                String idProd = splitted[0];
                System.out.println(idProd);
                int qta = Integer.parseInt(splitted[1]);
                int prezzoMin = Integer.parseInt(splitted[2]);

                int newPrice = trovaPrezzo(prezzoMin);

                System.out.println("Ho ricevuto una richiesta per il prodotto "+idProd+" per una quantità "+qta+" al prezzo minimo di "+prezzoMin+".\n La mia offerta è di "+newPrice);

                inviaOfferta(newPrice);
            }
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    private int trovaPrezzo(int max){
        Random rand = new Random();
        int res = rand.nextInt(max)+1;
        return res;
    }

    private void inviaOfferta(int newPrice){
        try{
            Socket client = new Socket(server, portTCP);
            String res = id+"_"+newPrice;

            PrintWriter pw = new PrintWriter(client.getOutputStream(), true);
            pw.println(res);
            System.out.println("Ho inviato l'offerta al server.");
            client.close();
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        Fornitore f1 = new Fornitore("127.0.3.1", 1);
        f1.joinMulticast();
    }
}
