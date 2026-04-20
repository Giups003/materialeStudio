package it.unical.dimes.reti.usermade.Appello19Giugno2023;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.PrintWriter;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.net.Socket;
import java.util.LinkedList;
import java.util.Random;

public class Utente {

    private final static int portTCP=4000, portUDP=5000;
    private final static String multicastAdd="230.0.0.1";

    private String serverAdd;
    private static InetAddress addr;
    private static LinkedList<Integer> sondaggi= new LinkedList<>();


    public Utente(String serverAdd) {
        this.serverAdd = serverAdd;
        try{
            addr = InetAddress.getByName(serverAdd);
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        Utente u = new Utente("127.0.4.1");
        try{
            MulticastSocket multicast = new MulticastSocket(portUDP);
            InetAddress group = InetAddress.getByName("230.0.0.1");
            multicast.joinGroup(group);

            System.out.println("Mi sono iscritto al gruppo multicast.");
            byte[] buf = new byte[256];
            DatagramPacket dp = new DatagramPacket(buf, buf.length);
            multicast.receive(dp);
            String[] sondaggio = new String(dp.getData()).split("_");
            int ID = Integer.parseInt(sondaggio[0]);
            String nome = sondaggio[1];
            sondaggi.add(ID);

            System.out.println("Ho ricevuto il sondaggio con ID: "+ID+" e nome "+nome);

            System.out.println("Voglio partecipare al sondaggio con ID: "+sondaggi.getLast());

            Socket client = new Socket(addr, portTCP);
            PrintWriter pw = new PrintWriter(client.getOutputStream(), true);
            pw.println(sondaggi.getLast());
            System.out.println("Ho inviato la richiesta al server per il sondaggio "+sondaggi.getLast());

            ObjectInputStream ois = new ObjectInputStream(client.getInputStream());
            Sondaggio s = (Sondaggio) ois.readObject();
            LinkedList<String> domande = s.getDomande();

            String res=null;
            if(! domande.isEmpty()){
                RispostaSondaggio risposte = new RispostaSondaggio();
                LinkedList<String> resList = new LinkedList<>();
                System.out.println("Ho ricevuto le domande.");
                for(String d : domande){
                    double scelta = Math.random();
                    if(scelta>0.5) res = "SI";
                    else res = "NO";
                    resList.add(res);
                }
                risposte.setRisposte(resList);
                ObjectOutputStream oos = new ObjectOutputStream(client.getOutputStream());
                oos.writeObject(risposte);
                System.out.println("Ho inviato le riposte al server. Chiudo il canale");
                client.close();
            }
            else{
                System.out.println("Il sondaggio è scaduto. Chiudo il canale.");
                client.close();
            }

        }catch(IOException e){
            e.printStackTrace();
        }catch(ClassNotFoundException e){
            e.printStackTrace();
        }

    }


}
