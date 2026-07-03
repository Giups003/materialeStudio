package appello_08_11_2024;
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {

    private static int progr = 1;

    private int idClient;

    private int tPort, gPort;

    private InetAddress gAddress;

    public Client(int tPort, String gAddress, int gPort) throws Exception {
        idClient = progr;
        progr++;
        this.tPort = tPort;
        this.gPort = gPort;
        this.gAddress = InetAddress.getByName(gAddress);
    }

    public int getIdClient() {
        return idClient;
    }

    class RiceviNotifiche extends Thread {

        @Override
        public void run() {
            while(true) {
                try {
                    MulticastSocket socket = new MulticastSocket(gPort);
                    socket.joinGroup(gAddress);
                    while(true) {
                        byte[] buf = new byte[128];
                        DatagramPacket packet = new DatagramPacket(buf, buf.length);
                        socket.receive(packet);
                        String msg = new String(packet.getData());
                        System.out.println(msg);
                    }
                }catch(Exception e) {}

            }
        }
    }

    public void avvia() throws Exception {
        new RiceviNotifiche().start();
        Scanner sc = new Scanner(System.in);
        while(true) {
            System.out.print("Inserire valuta di partenza: ");
            String valutaIN = sc.nextLine();
            System.out.print("Inserire valuta di destinazione: ");
            String valutaOUT = sc.nextLine();
            System.out.print("Inserire importo: ");
            double importo = Double.parseDouble(sc.nextLine());
            //idClient-valutaIN-valutaOUT-importo
            String msg = this.getIdClient()+"-"+valutaIN+"-"+valutaOUT+"-"+importo;
            InetAddress addr = InetAddress.getByName("localhost");
            Socket s = new Socket(addr, tPort);
            ObjectInputStream ois = new ObjectInputStream(s.getInputStream());
            PrintWriter pw = new PrintWriter(s.getOutputStream(), true);
            pw.println(msg);
            Object risposta = ois.readObject();
            System.out.println(risposta);
        }
    }

    public static void main(String[] args) throws Exception {
        Client c = new Client(2222, "239.255.0.1", 5000);
        c.avvia();
    }
}
