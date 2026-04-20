package it.unical.dimes.reti.usermade.Appello20Gennaio2021;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.util.Calendar;
import java.util.Random;

public class Sensore {
    private static final int portUDP=4000, portMul=5000;
    private String ip;
    private static final String mulIP="230.0.0.1";
    private InetAddress server, group;
    private int id;

    public Sensore(String ip, int id){
        this.ip = ip;
        this.id = id;
        try{
            server = InetAddress.getByName(ip);
            group = InetAddress.getByName(mulIP);
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public void joinMulticast(){
        try{
            MulticastSocket socket = new MulticastSocket();
            byte[] buf = new byte[256];
            DatagramPacket packet = new DatagramPacket(buf, buf.length);

            socket.joinGroup(group);
            System.out.println("Mi sono iscritto al gruppo multicast.");
            socket.receive(packet);

        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public void inviaMisurazione(){
       try{
           while(true) {
               Random rand = new Random();

               double valore = rand.nextDouble();
               long now = Calendar.getInstance().getTimeInMillis();
               Misura m = new Misura(id, valore, now);

               System.out.println("Ho generato la misurazione " + m.toString());

               DatagramSocket ds = new DatagramSocket();
               byte[] buf = new byte[256];

               ByteArrayOutputStream baos = new ByteArrayOutputStream();
               ObjectOutputStream oos = new ObjectOutputStream(baos);
               oos.writeObject(m);
               oos.flush();
               buf = baos.toByteArray();

               DatagramPacket dp = new DatagramPacket(buf, buf.length, server, portUDP);
               ds.send(dp);
               System.out.println("Ho inviato la misurazione.");

               Thread.sleep(5*60*1000); //invia ogni 5 minuti;
           }
       }catch(IOException e){
           e.printStackTrace();
       }catch(InterruptedException e){
           e.printStackTrace();
       }
    }

    public static void main(String[] args) throws InterruptedException, IOException {
        Sensore s1 = new Sensore("127.0.3.1", 2);
        s1.inviaMisurazione();
        s1.joinMulticast();
    }
}
