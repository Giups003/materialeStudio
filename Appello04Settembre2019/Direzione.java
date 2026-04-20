package it.unical.dimes.reti.usermade.Appello04Settembre2019;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class Direzione {
    private final static int direzioneUDP=5000;
    private static String hostname;
    private static DatagramSocket ds;
    private boolean inArrivo=true;

    private static InetAddress ip;

    public Direzione(String hostname) {
        this.hostname = hostname;
        try{
            ip = InetAddress.getByName(hostname);
            init();
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    private void init(){
        try{
            ds = new DatagramSocket(direzioneUDP);
            System.out.println("Direzione avviato.");
            while(inArrivo){
                byte[] buf = new byte[256];
                DatagramPacket dp = new DatagramPacket(buf, buf.length);
                ds.receive(dp);

                ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(buf));
                Statistica s = (Statistica) ois.readObject();
                if(s==null){
                    inArrivo=false;
                }
                else System.out.println(s.toString());
            }
        }catch(IOException e){
            e.printStackTrace();
        }catch(ClassNotFoundException e){
            e.printStackTrace();
        }
    }
}
