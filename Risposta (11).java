package appello_11_01_2023;
import java.net.*;
import java.io.*;
import java.util.concurrent.TimeUnit;

public class Sensore {

    private static int progr = 1;

    private static final String hostname = "localhost";
    private static final int portaSensori = 4000;

    private int id;

    public Sensore() {
        id = progr;
        progr++;
    }

    private Misura generaMisura() {
        //TODO
        return null;
    }

    public void inviaMisura() throws Exception{
        long attesa = TimeUnit.MINUTES.toMillis(5);
        DatagramSocket socket = new DatagramSocket();
        InetAddress addr = InetAddress.getByName(hostname);
        while(true) {
            Misura m = generaMisura();
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ObjectOutputStream oos = new ObjectOutputStream(bos);
            oos.writeObject(m);
            oos.flush();
            byte[] buf = bos.toByteArray();
            DatagramPacket packet = new DatagramPacket(buf, buf.length, addr, portaSensori);
            socket.send(packet);
            oos.close();
            bos.close();
            Thread.sleep(attesa);
        }
    }

    public static void main(String[] args) throws Exception{
        new Sensore().inviaMisura();
    }


}
