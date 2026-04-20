package it.unical.dimes.reti.usermade;

import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.util.Arrays;

public class MulticastClientTest {

    public static void main(String[] args) {
        try{
            MulticastSocket client= new MulticastSocket(37892);
            InetAddress group= InetAddress.getByName("235.2.1.1");
            client.joinGroup(group);
            for (int i = 0; i < 100; i++) {
                byte[] buf= new byte[256];
                DatagramPacket packet= new DatagramPacket(buf, buf.length);
                client.receive(packet);
                String data= Arrays.toString(packet.getData());
                System.out.println("Time: "+data);

            }
            client.leaveGroup(group);
            client.close();
        }catch (Exception e){
            e.printStackTrace();
        }
    }
}
