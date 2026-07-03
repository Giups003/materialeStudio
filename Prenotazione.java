package appello_12_07_2022;
import java.net.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class Server {

    private static final String gAddress = "230.0.0.1";
    private static final int gPort = 3000;

    private static final int portaResi = 5000;

    private Map<String, Double> prodotti; //prodotto -> prezzo
    //non sincronizzata perché non viene mai modificata


    private Map<String, Offerta> offerte; //prodotto -> offerta
    private Map<Integer, Richiesta> ordiniProcessati; //id -> ordine

    private static AtomicInteger progr = new AtomicInteger(1);

    public Server(Map<String, Double> prodotti) {
        this.prodotti = prodotti;
        offerte = Collections.synchronizedMap(new HashMap<>());
        ordiniProcessati = Collections.synchronizedMap(new HashMap<>());
    }

    private void invioMulticast(String msg) throws Exception{
        InetAddress group = InetAddress.getByName(gAddress);
        MulticastSocket socket = new MulticastSocket();
        byte[] buf = msg.getBytes();
        DatagramPacket packet = new DatagramPacket(buf, buf.length, group, gPort);
        socket.send(packet);
        socket.close();
    }

    private void creaOfferta(String prodotto, double prezzo) throws Exception{
        Random random = new Random();
        int porta = random.nextInt(1001)+6000;
        int sconto = random.nextInt(21)+10;
        int pezzi = random.nextInt(901)+100;
        Offerta o = new Offerta(porta, prodotto, prezzo, pezzi, sconto);
        offerte.put(prodotto, o); //thread safe
        new GestoreOfferta(prodotto).start();
        new GestoreRichieste(porta, prodotto).start();
        invioMulticast(o.toString());
    }

    private void generaOfferte() throws Exception{
        Random random = new Random();
        long frequenzaOfferte = TimeUnit.MINUTES.toMillis(30); // Genera una nuova offerta ogni 30 minuti

        while (true) {
            // Attende il tempo specificato prima di generare una nuova offerta
            Thread.sleep(frequenzaOfferte);

            // Sincronizzazione per evitare conflitti durante l'accesso ai prodotti e alle offerte
            synchronized (offerte) {
                // Filtra i prodotti che non sono già in offerta attiva
                List<String> prodottiDisponibili = prodotti.keySet().stream()
                        .filter(prodotto -> !offerte.containsKey(prodotto) || !offerte.get(prodotto).getStatus())
                        .collect(Collectors.toList());

                // Se ci sono prodotti disponibili, sceglie uno casualmente
                if (!prodottiDisponibili.isEmpty()) {
                    String prodottoSelezionato = prodottiDisponibili.get(random.nextInt(prodottiDisponibili.size()));
                    double prezzoOriginale = prodotti.get(prodottoSelezionato);

                    // Crea una nuova offerta per il prodotto selezionato
                    creaOfferta(prodottoSelezionato, prezzoOriginale);
                }
            }
        }
    }

    public void avvia() throws Exception {
        new ServizioNotifica().start();
        new GestoreResi().start();
        generaOfferte();
    }

    class GestoreOfferta extends Thread {

        String prodotto;

        public GestoreOfferta(String prodotto) {
            this.prodotto = prodotto;
        }

        @Override
        public void run() {
            try{
                long attesa = TimeUnit.HOURS.toMillis(3);
                Thread.sleep(attesa);
                Offerta o = offerte.get(prodotto); //thread safe - operazione singola su mappa sincronizzata
                o.termina(); //thread safety garantita da atomic boolean
            }catch(Exception e) {}
        }
    }

    class GestoreRichieste extends Thread {

        int porta;
        String prodotto;

        public GestoreRichieste(int porta, String prodotto) {
            this.porta = porta;
            this.prodotto = prodotto;
        }

        @Override
        public void run() {
            try{
                ServerSocket server = new ServerSocket(porta);
                while(true) {
                    Socket s = server.accept();
                    Thread gestoreRichiesta = new Thread(()->{
                        try{
                            ObjectInputStream ois = new ObjectInputStream(s.getInputStream());
                            PrintWriter pw = new PrintWriter(s.getOutputStream(), true);
                            Richiesta r = (Richiesta)ois.readObject();
                            String prod = r.getProdotto();
                            int pezzi = r.getPezzi();
                            if(!prod.equals(prodotto)) {
                                pw.println("-1#-1");
                            }else {
                                Offerta o = offerte.get(prodotto); //thread safe
                                double importoTotale = 0.0;
                                if(o.getStatus()) {
                                    int pezziOfferta = o.pezziVenduti(pezzi);
                                    importoTotale += pezziOfferta*o.getPrezzoScontato();
                                    importoTotale += (pezzi-pezziOfferta)*o.getPrezzo();
                                }else {
                                    importoTotale = o.getPrezzo()*pezzi;
                                }
                                int id = progr.getAndAdd(1);
                                r.setId(id);
                                r.setImportoTotale(importoTotale);
                                r.setTimestamp();
                                ordiniProcessati.put(id, r); //thread safety garantita
                                pw.println(id+"#"+importoTotale);
                            }
                            pw.close();
                            ois.close();
                            s.close();
                        }catch(Exception e) {}
                    });
                    gestoreRichiesta.start();
                }
            }catch(Exception e) {}
        }
    }

    class ServizioNotifica extends Thread {
        @Override
        public void run() {
            long attesa = TimeUnit.MINUTES.toMillis(30);
            try {
                while(true) {
                    Thread.sleep(attesa);
                    synchronized (offerte) {
                        for (Map.Entry<String, Offerta> e : offerte.entrySet()) {
                            Offerta o = e.getValue();
                            if(o.getStatus() && o.getPezzi()>0)
                                invioMulticast(o.toString());
                        }
                    }
                }
            }catch (Exception e) {}
        }
    }

    class GestoreResi extends Thread {
        @Override
        public void run() {
            try {
                ServerSocket server = new ServerSocket(portaResi);
                long tempoMassimo = TimeUnit.DAYS.toMillis(7);
                while(true) {
                    Socket s = server.accept();
                    Thread gestoreReso = new Thread(()->{
                        try{
                            BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()));
                            PrintWriter pw = new PrintWriter(s.getOutputStream(), true);
                            int id = Integer.parseInt(br.readLine());
                            boolean flag = ordiniProcessati.containsKey(id); //thread safe
                            if(!flag) {
                                pw.println(0);
                            }else {
                                Richiesta r = ordiniProcessati.get(id); //thread safe
                                long deadline = r.getTimestamp().getTimeInMillis() + tempoMassimo;
                                long now = Calendar.getInstance().getTimeInMillis();
                                double rimborso = 0;
                                if(now <= deadline) {
                                    rimborso+=r.getImportoTotale();
                                }
                                pw.println(rimborso);
                            }
                            pw.close();
                            br.close();
                            s.close();
                        }catch(Exception e) {}
                    });
                    gestoreReso.start();
                }
            }catch(Exception e) {}
        }

    }


    public static void main(String[] args) {
        try {
            Map<String, Double> prodotti = new HashMap<>();
            prodotti.put("Prodotto1", 100.0);
            prodotti.put("Prodotto2", 200.0);
            prodotti.put("Prodotto3", 300.0);

            Server server = new Server(prodotti);
            System.out.println("Server avviato...");
            server.avvia();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


}
