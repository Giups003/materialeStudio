package appello_05_2020;
import java.net.*;
import java.io.*;
import java.util.*;

public class Server {

    private static final int portaOfferte = 3000;
    private static final int portaRisultati = 4000;

    private Map<String, Prodotto> prodotti;
    private Map<String, List<Offerta>> offerte;

    public Server() {
        prodotti = Collections.synchronizedMap(new HashMap<>());
        offerte = Collections.synchronizedMap(new HashMap<>());
    }

    public void avviaAsta(Prodotto p) {
        prodotti.put(p.getCodice(), p); //thread safe
        offerte.put(p.getCodice(), Collections.synchronizedList(new LinkedList<>())); //thread safe
        new GestoreAsta(p.getCodice()).start();
    }

    public void riceviOfferte() throws Exception {
        ServerSocket server = new ServerSocket(portaOfferte);
        while(true) {
            Socket s = server.accept();
            Thread gestoreOfferta = new Thread(()->{
                try {
                    ObjectInputStream ois = new ObjectInputStream(s.getInputStream());
                    PrintWriter pw = new PrintWriter(s.getOutputStream(), true);
                    Offerta offerta = (Offerta)ois.readObject();
                    String codiceProdotto = offerta.getCodiceProdotto();
                    String msg="";
                    boolean flag = prodotti.containsKey(codiceProdotto);
                    if(!flag)
                        msg = "non valida";
                    else {
                        Prodotto p = prodotti.get(codiceProdotto); //thread safe
                        Calendar deadline = p.getDeadline();
                        int prezzoMin = p.getPrezzoMinimo();
                        int cifraOfferta = offerta.getCifraOfferta();
                        Calendar now = Calendar.getInstance();

                        if(now.compareTo(deadline) >= 0)
                            msg = "SCADUTA";
                        else if(cifraOfferta < prezzoMin)
                            msg = "TROPPO BASSA";
                        else {
                            msg = "OK";
                            List<Offerta> lista = offerte.get(codiceProdotto); //thread safe
                            lista.add(offerta); //thread safe
                        }
                    }
                    pw.println(msg);
                    pw.close();
                    ois.close();
                    s.close();
                }catch(Exception e) {}
            });
            gestoreOfferta.start();
        }
    }

    class GestoreAsta extends Thread {
        String codProdotto;

        public GestoreAsta(String codProdotto) {
            this.codProdotto = codProdotto;
        }

        @Override
        public void run() {
            try{
                Calendar now = Calendar.getInstance();
                Prodotto p = prodotti.get(codProdotto); //thread safe
                Calendar deadline = p.getDeadline();
                long attesa = deadline.getTimeInMillis() - now.getTimeInMillis();
                Thread.sleep(attesa);

                List<Offerta> listaOfferte = offerte.get(codProdotto);
                int offertaMax = Integer.MIN_VALUE;
                InetAddress vincitore=null;

                List<InetAddress> destinatari = new ArrayList<>(listaOfferte.size());

                synchronized (listaOfferte) {
                    for(Offerta o : listaOfferte) {
                        destinatari.add(o.getCliente());
                        if(o.getCifraOfferta() > offertaMax) {
                            offertaMax = o.getCifraOfferta();
                            vincitore = o.getCliente();
                        }
                    }
                }

                if(!destinatari.isEmpty()) {
                    DatagramSocket socket = new DatagramSocket();
                    String msgVincitore = "VINCITORE_["+codProdotto+"]";
                    String msgPartecipanti = "NON_VINCITORE_["+codProdotto+"]";

                    byte[] buf = msgVincitore.getBytes();
                    DatagramPacket packet = new DatagramPacket(buf, buf.length, vincitore, portaRisultati);
                    socket.send(packet);

                    buf = msgPartecipanti.getBytes();
                    for(InetAddress addr : destinatari) {
                        if(!addr.equals(vincitore)) {
                            packet = new DatagramPacket(buf, buf.length, addr, portaRisultati);
                            socket.send(packet);
                        }
                    }
                    socket.close();
                }

            }catch(Exception e) {}
        }
    }

}
