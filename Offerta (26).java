package appello_15_01_2020;
import java.net.*;
import java.io.*;
import java.util.*;

public class Gestore {

    private static final int portaClienti = 1111;
    private static final String gAddress = "224.3.2.1";
    private static final int gPort = 2222;
    private static final int portaCentriBenessere = 3333;

    private void invioMulticast(String richiesta) throws IOException{
        MulticastSocket socket = new MulticastSocket();
        InetAddress group = InetAddress.getByName(gAddress);
        byte[] buf = richiesta.getBytes();
        DatagramPacket packet = new DatagramPacket(buf, buf.length, group, gPort);
        socket.send(packet);
        socket.close();
    }

    private List<String> riceviOfferte() throws IOException{
        List<String> ret = Collections.synchronizedList(new LinkedList<String>());
        try {
            ServerSocket server = new ServerSocket(portaCentriBenessere);
            server.setSoTimeout(60*1000);
            while(true) {
                Socket s = server.accept();
                Thread gestoreOfferta = new Thread(()->{
                    try {
                        BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()));
                        String offerta = br.readLine();
                        ret.add(offerta); //thread safe
                        br.close();
                        s.close();
                    }catch(IOException e) {}
                });
                gestoreOfferta.start();
            }
        }catch(SocketTimeoutException e) {
            return ret;
        }
    }

    public void riceviRichieste() throws IOException {
        ServerSocket server = new ServerSocket(portaClienti);
        while(true) {
            Socket s = server.accept();
            Thread gestoreRichiesta = new Thread(()->{
                try {
                    BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()));
                    ObjectOutputStream oos = new ObjectOutputStream(s.getOutputStream());
                    String richiesta = br.readLine();
                    invioMulticast(richiesta);
                    List<String> offerte = riceviOfferte();
                    oos.writeObject(offerte);
                    oos.flush();
                    oos.close();
                    br.close();
                    s.close();
                }catch(Exception e) {}
            });
            gestoreRichiesta.start();
        }
    }

    public static void main(String[] args) throws Exception{
        new Gestore().riceviRichieste();
    }
}
