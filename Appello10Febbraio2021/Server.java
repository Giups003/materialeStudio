package it.unical.dimes.reti.usermade.Appello10Febbraio2021;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.PrintWriter;
import java.net.*;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.Semaphore;

import static java.util.Date.parse;

public class Server {
    private final static int portTCP=3000, portUDP=4000, portMulticast=6000;
    private final static String multicastIP="230.0.0.1";
    private InetAddress group;

    private Semaphore mutex = new Semaphore(1);

    private final static int OK=1, CLIENT_NOT_FOUND=0, PRODUCT_NOT_FOUND=-1;

    private Map<Integer, Integer> prodotti; //<IdProd, qta>
    private Map<Integer, HashMap<String, Integer>> acquisti; //<idAgente, <data, <numero di ordini nel giorno data>>
    private LinkedList<Integer> clienti;
    private Map<Integer, InetAddress> indirizziClienti;

    public Server(Map<Integer, Integer> prod, List<Integer> clienti){
        prodotti = new HashMap<>(prod);
        this.clienti = new LinkedList<>(clienti);
        acquisti = Collections.synchronizedMap(new HashMap<>());
        indirizziClienti = Collections.synchronizedMap(new HashMap<>());

        try{
            group = InetAddress.getByName(multicastIP);
        }catch(IOException e){
            e.printStackTrace();
        }
        init();
    }

    private void init(){
        try{
            new InfoHandler().start();
            ServerSocket ss = new ServerSocket(portTCP);
            while(true){
                Socket s = ss.accept();
                new OrdineHandler(s).start();
            }
        }catch(IOException e){
            e.printStackTrace();
        }

    }

    class OrdineHandler extends Thread {
        private Socket client;

        public OrdineHandler(Socket s) {
            client = s;
            System.out.println("OrdineHandler avviato.");
        }

        public void run() {
            try {

                    ObjectInputStream ois = new ObjectInputStream(client.getInputStream());
                    Ordine o = (Ordine) ois.readObject();
                    System.out.println("Ho ricevuto dal client l'ordine " + o.toString());

                    int idAgente = o.getIdAgente();
                    int idProd = o.getIdProd();
                    int qta = o.getQta();

                    String res;
                    PrintWriter pw = new PrintWriter(client.getOutputStream(), true);

                    mutex.acquire();
                    if (!prodotti.containsKey(idProd) || prodotti.get(idProd) < qta) {
                        res = "ID_" + PRODUCT_NOT_FOUND;
                        System.out.println(res);
                        pw.println(res);
                    } else if (!clienti.contains(idAgente)) {
                        res = "ID_" + CLIENT_NOT_FOUND;
                        System.out.println(res);
                        pw.println(res);
                    } else {
                        res = "ID_" + OK;
                        System.out.println(res);
                        pw.println(res);

                        int quantita = prodotti.get(idProd);
                        quantita -= qta;
                        prodotti.put(idProd, quantita);

                        Date date = new Date();
                        String d = date.toString();
                        if (!acquisti.containsKey(idAgente) || acquisti.get(idAgente).isEmpty()) {
                            System.out.println("Utente " + idAgente + " appena creato.");

                            HashMap<String, Integer> acq = new HashMap<>();
                            acq.put(d, 1);
                            acquisti.put(idAgente, acq);

                        } else {
                            System.out.println("Utente " + idAgente + " già esistente. Aggiorno.");

                            HashMap<String, Integer> acq = acquisti.get(idAgente);
                            if (!acquisti.get(idAgente).containsKey(d) || acquisti.get(idAgente).get(d) == null) {
                                acq.put(d, 1);
                            } else {
                                int numOrdini = acq.get(d);
                                numOrdini++;
                                acq.put(d, numOrdini);
                            }
                        }
                        if (prodotti.get(idProd) <= 0) {
                            notificaFineProdotto(idProd);
                        }
                        indirizziClienti.put(idAgente, client.getInetAddress());
                        client.close();
                    }

                    mutex.release();


            } catch (IOException e) {
                e.printStackTrace();
            } catch (ClassNotFoundException e) {
                e.printStackTrace();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        private void notificaFineProdotto(int id){
            try{
                MulticastSocket ms = new MulticastSocket();
                byte[]buf = new byte[256];
                String res = "Prodotto "+id+" terminato.";

                buf = res.getBytes();

                DatagramPacket dp = new DatagramPacket(buf, buf.length, group, portMulticast);
                ms.send(dp);

                System.out.println("Ho notificato i clienti della fine del prodotto.");
                ms.close();

            }catch(IOException e){
                e.printStackTrace();
            }
        }
    }

    class InfoHandler extends Thread {
        private DatagramSocket ds ;

        public InfoHandler(){
            System.out.println("InfoHandler avviato.");
        }

        public void run(){
            try{
                ds = new DatagramSocket(portUDP);
                while(true){

                    byte[] buf = new byte[256];
                    DatagramPacket dp = new DatagramPacket(buf, buf.length);

                    ds.receive(dp);
                    String[] range = new String(dp.getData()).split("_");

                    Integer idAgente = Integer.parseInt(range[0]);
                    String start = range[1];
                    String end = range[2];
                    int qta = getOrdini(start, end, idAgente);

                    String res = "Ordini totali tra "+start+" e "+end+": "+qta;

                    byte[] buf2 = new byte[256];
                    buf2 = res.getBytes();

                    DatagramPacket dp2 = new DatagramPacket(buf2, buf2.length, indirizziClienti.get(idAgente), portUDP);
                    ds.send(dp2);
                    System.out.println("Risposta al client: "+res);

                    //ds.close();

                }
            }catch(IOException e){
                e.printStackTrace();
            }
        }

        private int getOrdini(String start, String end, int id){
            int num = 0;
            HashMap<String, Integer> ordini = acquisti.get(id);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date startDay = null;
            Date endDay = null;

            try {
                startDay = sdf.parse(start);
                endDay = sdf.parse(end);
            } catch (ParseException e) {
                e.printStackTrace();
                return num;
            }

            for(String data : ordini.keySet()){
                Date d = new Date(data);
                if(d.after(startDay) && d.before(endDay)){
                    int qta = ordini.get(data);
                    num+=qta;
                }
            }

            return num;
        }
    }

    public static void main(String[] args){
        HashMap<Integer, Integer> prodotti = new HashMap<>();
        prodotti.put(1, 10);
        prodotti.put(2, 3);
        prodotti.put(3, 5);

        LinkedList<Integer> client = new LinkedList<>();
        client.add(1);
        client.add(2);
        client.add(3);
        client.add(4);

        Server server = new Server(prodotti, client);
    }

}
