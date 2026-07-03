package appello_08_11_2024;
import java.net.*;
import java.io.*;
import java.util.HashMap;
import java.util.Random;
import java.util.StringTokenizer;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Server {

    private int K;
    private int tPort;
    private int gPort;
    private InetAddress gAddress;

    private AtomicInteger connessioniAttive;
    //private AtomicInteger conversioniEffettuate;
    private int conversioniEffettuate;
    private Semaphore mutex = new Semaphore(1);
    private double sommaTassiCambio = 0.0;
    private HashMap<String, String> valute;

    public Server(int K, int tPort, String gAddress, int gPort) throws Exception{
        this.K = K; //supposto intero positivo >0
        this.tPort = tPort;
        this.gAddress = InetAddress.getByName(gAddress);
        this.gPort = gPort;
        connessioniAttive = new AtomicInteger(0);
        //conversioniEffettuate = new AtomicInteger(0);
        conversioniEffettuate = 0;
        valute = new HashMap<String, String>();
    }

    public void avvia() throws Exception{
        new ServizioNotifica().start();
        ServerSocket server = new ServerSocket(tPort);
        while(true) {
            Socket incoming = server.accept();
            new GestoreConnessione(incoming).start();
        }
    }

    public void aggiungiValuta(String valuta) {
        valute.put(valuta, valuta);
    }


    class GestoreConnessione extends Thread {

        private Socket s;

        public GestoreConnessione(Socket incoming) {
            s = incoming;
        }

        @Override
        public void run() {
           try {
               //idClient-valutaIN-valutaOUT-importo
               BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()));
               ObjectOutputStream oos = new ObjectOutputStream(s.getOutputStream());
               if(connessioniAttive.get()>=10) {
                   oos.writeObject(new Risposta(-1,-1));
                   s.close();
               }else {
                   String line = br.readLine();
                   StringTokenizer st = new StringTokenizer(line, "-");
                   int idClient = Integer.parseInt(st.nextToken());
                   String valutaIN = st.nextToken();
                   String valutaOUT = st.nextToken();
                   double importo = Double.parseDouble(st.nextToken());
                   if(idClient > K || (!valute.containsKey(valutaIN)) || (!valute.containsKey(valutaOUT))) {
                       String msg = "Errore";
                       oos.writeObject(msg);
                       s.close();
                   }else {
                       connessioniAttive.incrementAndGet();
                       Random random = new Random();
                       double tassoCambio = 4.9*Math.random() + 0.1;
                       Risposta r = new Risposta(importo*tassoCambio, tassoCambio);
                       oos.writeObject(r);
                       s.close();
                       connessioniAttive.decrementAndGet();
                       mutex.acquire();
                       //conversioniEffettuate.incrementAndGet();
                       conversioniEffettuate++;
                       sommaTassiCambio += tassoCambio;
                       mutex.release();
                   }
               }

           }catch (Exception e) {}

        }
    }

    class ServizioNotifica extends Thread {

        @Override
        public void run() {
            try {
                MulticastSocket socket = new MulticastSocket();
                long attesa = TimeUnit.MINUTES.toMillis(15);
                while(true) {
                    Thread.sleep(attesa);
                    //int count = conversioniEffettuate.get();
                    mutex.acquire();
                    int count = conversioniEffettuate;
                    double tassoMedio;
                    if(count==0) {
                        tassoMedio = 0.0;
                    } else
                        tassoMedio = sommaTassiCambio/count;
                    //conversioniEffettuate.set(0);
                    conversioniEffettuate = 0;
                    sommaTassiCambio = 0.0;
                    mutex.release();
                    String msg = "Conversioni elaborate: "+count+"\nTasso di cambio medio: "+tassoMedio;
                    byte[] buf = msg.getBytes();
                    DatagramPacket packet = new DatagramPacket(buf, buf.length, gAddress, gPort);
                    socket.send(packet);
                }
            }catch(Exception e) {}

        }
    }

    public static void main(String[] args) throws Exception {
        int tPort = 2222;
        int gPort = 5000;
        String gAddress = "239.255.0.1";
        int K = 20;
        Server server = new Server(K, tPort, gAddress, gPort);
        server.aggiungiValuta("EUR");
        server.aggiungiValuta("USD");
        server.aggiungiValuta("GBP");
        server.avvia();
    }
}
