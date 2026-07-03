package appello_11_11_2022;
import java.io.*;
import java.net.*;
import java.util.*;

public class Client {

    private static final int tPort = 1111;

    private static final String gAddress = "230.0.0.1";

    private static final int mPort = 4000;

    private static final String hostname = "localhost";

    public static void main(String[] args) throws Exception {

        InetAddress gAddr = InetAddress.getByName(gAddress);
        MulticastSocket mSocket = new MulticastSocket(mPort);
        mSocket.joinGroup(gAddr);

        InetAddress tAddr = InetAddress.getByName(hostname);
        Socket s = new Socket(tAddr, tPort);

        byte[] buf = new byte[128];
        DatagramPacket packet = new DatagramPacket(buf, buf.length);
        mSocket.receive(packet);
        System.out.println(new String(packet.getData()));

        Scanner sc = new Scanner(System.in);
        System.out.println("Inserire richiesta calcolo: ");
        String msg = sc.nextLine();

        PrintWriter pw = new PrintWriter(s.getOutputStream(), true);
        ObjectInputStream ois = new ObjectInputStream(s.getInputStream());

        pw.println(msg);

        System.out.println(ois.readObject());

    }
}
