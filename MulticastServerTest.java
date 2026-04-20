package it.unical.dimes.reti.usermade;

import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.util.Date;

public class MulticastServerTest {
    private final static int port= 37892;
    private static MulticastSocket server=null;

    public static void main(String[] args) {
        try{
            server= new MulticastSocket(port);
            String date= new Date().toString();

            int n=1;
            while(n<=100){
                byte[] buf= date.getBytes();
                InetAddress group= InetAddress.getByName("235.2.1.1");

                DatagramPacket packet= new DatagramPacket(buf, buf.length, group, port);

                server.send(packet);
                System.out.println("Broadcasting group: "+group.toString()+ "\n Content: "+date);
                Thread.sleep(1000);
                n++;
            }
            server.close();
        }catch (Exception e){
            e.printStackTrace();
        }
    }
}
