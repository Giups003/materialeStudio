package appello_11_11_2022;
import java.net.*;
import java.io.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.StringTokenizer;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

public class Server {

    private Server() {}

    private static final int tPort = 1111;

    private static final String gAddress = "230.0.0.1";

    private static final int mPort = 4000;

    private static Map<InetAddress, Integer> calcoliEseguiti;

    private static final int N = 20;

    private static Semaphore mutex = new Semaphore(1);

    private static double maxX=-1;
    private static double maxY=-1;

    private void avviaServer() throws Exception {
        calcoliEseguiti = Collections.synchronizedMap(new HashMap<InetAddress, Integer>());
        ServerSocket server = new ServerSocket(tPort);
        new GestoreNotifiche().start();
        while(true) {
            Socket s = server.accept();
            new GestoreConnessione(s).start();
        }
    }

    public static void main(String[] args) throws Exception {

        new Server().avviaServer();
    }


    class GestoreConnessione extends Thread {


        private Socket s;
        public GestoreConnessione (Socket incoming) {
            s = incoming;
        }

        @Override
        public void run() {
            try {
                BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()));
                ObjectOutputStream oos = new ObjectOutputStream(s.getOutputStream());
                String line;
                while(true) {
                    line = br.readLine();
                    if(line==null)
                        break;
                    InetAddress addr = s.getInetAddress();
                    if(!calcoliEseguiti.containsKey(addr))
                        calcoliEseguiti.put(addr, 0);
                    if(calcoliEseguiti.get(addr) >= N) {
                        oos.writeObject(new Risposta(-1, -1));
                        oos.flush();
                    }else {
                        StringTokenizer st = new StringTokenizer(line, "#");
                        String titolo = st.nextToken();
                        int count = 0;
                        double sum = 0;
                        while(st.hasMoreTokens()) {
                            sum += Double.parseDouble(st.nextToken());
                            count++;
                        }
                        double X = sum;
                        double Y = sum/count;
                        oos.writeObject(new Risposta(X, Y));
                        oos.flush();
                        int numCalcoli = calcoliEseguiti.get(addr);
                        calcoliEseguiti.put(addr, numCalcoli+1);
                        mutex.acquire();
                        if(X>maxX)
                            maxX=X;
                        if(Y>maxY)
                            maxY=Y;
                        mutex.release();
                    }

                }
            }catch(Exception e) {}
        }
    }


    class GestoreNotifiche extends Thread {

        @Override
        public void run() {
            try{
                InetAddress gAddr = InetAddress.getByName(gAddress);
                MulticastSocket socket = new MulticastSocket();
                //long attesa = TimeUnit.MINUTES.toMillis(10);
                long attesa = TimeUnit.SECONDS.toMillis(2);
                while(true) {
                    Thread.sleep(attesa);
                    String msg = "Valori massimi attuali calcolati : "+new Risposta(maxX, maxY).toString();
                    byte[] buf = msg.getBytes();
                    DatagramPacket packet = new DatagramPacket(buf, buf.length, gAddr, mPort);
                    socket.send(packet);
                }
            }catch (Exception e) {}

        }
    }

}




