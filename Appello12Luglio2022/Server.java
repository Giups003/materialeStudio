package it.unical.dimes.reti.usermade.Appello12Luglio2022;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.Semaphore;

public class Server {

    private final static int portMulticast=3000, portTCPReso=5000;
    private final static String mulIP="230.0.0.1";
    private InetAddress multicastAdd;
    private Map<Integer, Double> prodotti; //<idProd, prezzo>
    private Map<Offerta, Integer> offerte; //<off, portaTCP>
    private Map<Integer, Double> ordini; //<idOrdine, importoTot>

    public Server(Map<Integer, Double> prodotti) {
        this.prodotti = Collections.synchronizedMap(prodotti);
        this.offerte = Collections.synchronizedMap(new HashMap<>());
        this.ordini = Collections.synchronizedMap(new HashMap<>());
        try{
            multicastAdd = InetAddress.getByName(mulIP);
            init();
        }catch(IOException e){
            e.printStackTrace();
        }catch(InterruptedException e){
            e.printStackTrace();
        }
    }

    private void init() throws InterruptedException {
        while(true){
            creaOfferta();
            apriRimborsi();
            Thread.sleep(1000*60);
        }
    }

    private void apriRimborsi(){
        ServerSocket serverSocket = null;
        try{
            serverSocket = new ServerSocket(portTCPReso);
                new RimborsiHandler(serverSocket).start();
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    private void creaOfferta(){
        Random rand = new Random();
        int index = rand.nextInt(prodotti.keySet().size()-1);
        double currPrice = prodotti.get(index);
        int numPezzi = rand.nextInt((1000-100)+1)+100;
        int sconto = rand.nextInt((30-10)+1)+10;
        double newPrice = (currPrice*sconto)/100;

        System.out.println("Ho generato una nuova offerta per il prodotto "+index+", con numero di pezzi "+numPezzi+", al prezzo di "+newPrice);
        Calendar now = Calendar.getInstance();
        Offerta off = new Offerta(index, numPezzi, newPrice, now);
        off.setStatus(true);

        int port = rand.nextInt((7000-6000)+1)+6000;

        while(offerte.containsKey(off)){
            System.out.println("Elementi già presenti sulla porta "+port+". Ricalcolo.");
            port = rand.nextInt((7000-6000)+1)+6000;
        }

        offerte.put(off, port);
        System.out.println("Nessuna porta precedentemente istanziata per "+port+", ne ho creata una.");
        comunicaOfferta(port, off);

    }

    private void comunicaOfferta(Integer p, Offerta off){
        String msg = p+"_"+off.getIdProd()+"_"+off.getPrezzoScontato()+"_"+off.getNumPezzi()+"_";
        try{
            MulticastSocket multicastSocket = new MulticastSocket();
            byte[] buf = new byte[256];
            buf = msg.getBytes();
            DatagramPacket dp = new DatagramPacket(buf, buf.length, multicastAdd, portMulticast);
            multicastSocket.send(dp);
            System.out.println("Ho inviato i dettagli dell'offerta sul gruppo multicast: "+msg);
            new OfferteHandler(off).start();

            multicastSocket.close();
        }catch(IOException e){
            e.printStackTrace();
        }

    }

    private void inviaAggiornamenti(Offerta off, int port){
        try{
            MulticastSocket multicastSocket = new MulticastSocket();
            while(off.getStatus()){
                Thread.sleep(1000*30);
                System.out.println("Invio l'aggiornamento sull'offerta.");
                int rimanenti = off.getNumPezzi();
                String agg = "Pezzi rimanenti: "+rimanenti;
                byte[] bus = new byte[256];
                bus = agg.getBytes();
                DatagramPacket dp2 = new DatagramPacket(bus, bus.length, multicastAdd, portMulticast);
                multicastSocket.send(dp2);
            }
            multicastSocket.close();
        }catch(IOException e){
            e.printStackTrace();
        }catch(InterruptedException e){
            e.printStackTrace();
        }

    }

    class OfferteHandler extends Thread{
        private Offerta off;
        private ServerSocket server;
        private MulticastSocket multicastSocket;
        private int port;
        private static int idOrdine=0;
        private Semaphore mutex = new Semaphore(1);

        public OfferteHandler(Offerta off){
            this.off = off;
            port = offerte.get(off);
        }

        public void run() {
            try{
                server = new ServerSocket(port);
                while(true){
                    Socket client = server.accept();
                    Calendar now = Calendar.getInstance();
                    if(now.get(Calendar.HOUR_OF_DAY)- off.getTime().get(Calendar.HOUR_OF_DAY)> 3 ) off.setStatus(false);
                    ObjectInputStream ois = new ObjectInputStream(client.getInputStream());
                    Richiesta req = (Richiesta) ois.readObject();
                    System.out.println("Ho ricevuto la richiesta "+req.toString());
                    mutex.acquire();
                    PrintWriter pw = new PrintWriter(client.getOutputStream(), true);
                    String msg = "";
                    double importoTot=0;
                    int id = req.getIdProd();
                    int numero = req.getNumPezzi();
                    if(off.getStatus()){
                        System.out.println("L'offerta è ancora valida. Procedo.");

                        if(id != off.getIdProd()){
                            System.out.println("Ordine fatto sulla porta sbagliata.");
                            msg = "Porta o codice prodotto sbagliato.";
                        }else if(numero > off.getNumPezzi()){
                            idOrdine++;
                            System.out.println("Non ci sono abbastanza pezzi disponibili.Applico il prezzo originale di vendita");
                            importoTot = numero*prodotti.get(id);
                            msg = idOrdine+"_"+importoTot;
                            int nuoviPezzi = off.getNumPezzi()-numero;
                            off.setNumPezzi(nuoviPezzi);
                            offerte.put(off, port);
                            ordini.put(idOrdine, importoTot);

                        }else{
                            idOrdine++;
                            System.out.println("Procedo con l'ordine.");
                           importoTot = numero*off.getPrezzoScontato();
                            msg = idOrdine+"_"+importoTot;
                            int nuoviPezzi = off.getNumPezzi()-numero;
                            off.setNumPezzi(nuoviPezzi);
                            offerte.put(off, port);
                            ordini.put(idOrdine, importoTot);
                        }
                    }else{
                        idOrdine++;
                        System.out.println("L'offerta è scaduta.Applico il prezzo originale di vendita");
                        importoTot = numero*prodotti.get(id);
                        msg = idOrdine+"_"+importoTot;
                        int nuoviPezzi = off.getNumPezzi()-numero;
                        off.setNumPezzi(nuoviPezzi);
                        offerte.put(off, port);
                        ordini.put(idOrdine, importoTot);
                    }
                    pw.println(msg);
                    System.out.println("Ho inviato il messaggio al client. Chiudo il canale.");
                    mutex.release();
                    client.close();
                }
            }catch(IOException e){
                inviaAggiornamenti(off, port);
                e.printStackTrace();
            }catch(ClassNotFoundException e){
                e.printStackTrace();
            }catch(InterruptedException e){
                e.printStackTrace();
            }
        }
    }
    class RimborsiHandler extends Thread{
        private ServerSocket server;

        public RimborsiHandler(ServerSocket server) {
            this.server = server;
        }

        public void run() {
            try{
                System.out.println("RimborsiHandler avviato.");
                server.setSoTimeout(1000*60*24*7); //rimborsi entro 7 giorni
                while(true){
                    Socket client = server.accept();
                    BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
                    Integer ord = Integer.parseInt(in.readLine());
                    System.out.println("Ho ricevuto una richiesta di rimborso per l'ordine: "+ord);
                    String rim = "";
                    PrintWriter pw = new PrintWriter(client.getOutputStream(), true);

                    if(!ordini.containsKey(ord)){
                        System.out.println("Ordine inesistente.");
                        rim = "inesistente";
                    }else{
                        System.out.println("Ordine esistente.");
                        rim = ""+ordini.get(ord);
                    }
                    pw.println(rim);
                    System.out.println("Ho inviato la risposta al rimborso. Chiudo il canale.");
                    client.close();
                }
            }catch(IOException e){
                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args){
        HashMap<Integer, Double> prodotti = new HashMap<>();
        prodotti.put(0, 12.80);
        prodotti.put(1, 15.00);
        prodotti.put(2, 23.60);

        Server server = new Server(prodotti);
    }


}
