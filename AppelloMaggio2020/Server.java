package it.unical.dimes.reti.usermade.AppelloMaggio2020;

import java.io.*;
import java.net.*;
import java.util.*;

public class Server {

    private List<Prodotto> prodotti;

    private final static int portTCP=3000;
    private final static int portUDP=4000;
    private final static String ok = "OK", bassa="TROPPO BASSA", scaduta="SCADUTA";

    private static ServerSocket serverSocket;
    private static DatagramSocket datagramSocket;

    public Server(List<Prodotto> prod){
        prodotti = new LinkedList<>(prod);
        init();
    }

    private void init(){
        try{
            serverSocket = new ServerSocket(portTCP);
            while(true){
                Socket s = serverSocket.accept();
                new AstaHandler(s).start();

            }
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    class AstaHandler extends Thread {
        private Socket client;
        private Prodotto prod;
        private Map<InetAddress, Integer> offerte; //<client id, importo>


        public AstaHandler(Socket s) {
            client = s;
            offerte = Collections.synchronizedMap(new HashMap<InetAddress, Integer>());
        }

        public void run() {
            System.out.println("AstaHandler started");
            try {
                BufferedReader br = new BufferedReader(new InputStreamReader(client.getInputStream()));
                String line=br.readLine();
                String[] splitted = line.split("_");
                int idProd = Integer.parseInt(splitted[0]);
                int importo = Integer.parseInt(splitted[1]);
                for(Prodotto p1 : prodotti){
                    if(p1.getID() == idProd){
                        prod = p1;
                    }
                }


                System.out.println("Ho ricevuto l'offerta per il prodotto " + prod.getID() + " di importo: " + importo + " dal client: " + client.getInetAddress());

                int scad = prod.getScadenza();
                client.setSoTimeout(scad);
                Calendar now = Calendar.getInstance();
                PrintWriter pw = new PrintWriter(client.getOutputStream(), true);
                String res;
                if (!isWithin(now, scad)) {
                    res = scaduta;
                    System.out.println("l'offerta è scaduta");

                } else {
                    if (importo < prod.getPrezzoMin()) {
                        res = bassa;
                        System.out.println("l'offerta troppo bassa");
                    } else {
                        res = ok;
                        offerte.put(client.getInetAddress(), importo);
                        System.out.println("l'offerta è registrata");
                    }
                }
                pw.println(res);

            } catch (IOException e) {
                inviaRisultati();
                e.printStackTrace();
            }
        }

        private void inviaRisultati() {
            try {
                System.out.println("Invio i risultati.");
                datagramSocket = new DatagramSocket(portUDP);
                InetAddress max = trovaMax();

                byte[] buf = new byte[256];
                String res = "VINCITORE_" + "[" +prod.getID()+"]";
                buf = res.getBytes();
                DatagramPacket dp = new DatagramPacket(buf, buf.length, max, portUDP);
                datagramSocket.send(dp);
                datagramSocket.close();

                for(InetAddress in : offerte.keySet()){
                    if(!in.equals(max)){
                        DatagramSocket ds = new DatagramSocket();
                        res = "NON VINCITORE_"+ "[" +prod.getID()+"]";
                        byte[] buf2 = new byte[256];
                        buf2 = res.getBytes();
                        dp = new DatagramPacket(buf2, buf2.length, in, portUDP);
                        ds.send(dp);
                        ds.close();
                    }
                }

            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        private InetAddress trovaMax(){
            int max = 0;
            InetAddress res =null;
            for(InetAddress in : offerte.keySet()){
                if(offerte.get(in)>max){
                    max = offerte.get(in);
                    res = in;
                }
            }
            return res;
        }

        private boolean isWithin(Calendar now, int scad) {
            if (now.get(Calendar.HOUR_OF_DAY) > scad) return false;
            return true;

        }
    }


    public static void main(String[] args){
        List<Prodotto> prodotti = new ArrayList<>();
        Prodotto p = new Prodotto(1, 200, 14);
        prodotti.add(p);
        Server server = new Server(prodotti);
    }
}
