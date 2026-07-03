package appello_11_07_2023;
import java.net.*;
import java.io.*;
import java.util.*;

public class Server {

    private static final int portaNegozi = 3000;
    private static final String gAddress = "230.0.0.1";
    private static final int gPort = 5000;
    private static final int portaClienti = 4000;
    private static final int portaNotifica = 6000;

    private Map<String, Map<String, List<Offerta>>> dbOfferte; //nazione -> prodotto -> lista offerte
    private Map<String, Map<String, List<InetAddress>>> servizioNotifiche; //nazione -> prodotto -> clienti interessati

    public Server() {
        dbOfferte = Collections.synchronizedMap(new HashMap<String, Map<String, List<Offerta>>>());
        servizioNotifiche = Collections.synchronizedMap(new HashMap<String, Map<String, List<InetAddress>>>());
    }

    private boolean verificaOfferta(Offerta o) {
        String nazione = o.getNazione();
        String prodotto = o.getProdotto();
        double prezzo = o.getPrezzo();
        Map<String, List<Offerta>> map = dbOfferte.get(nazione); //singola operazione thread safe
        if(map == null)
            return true;
        List<Offerta> lista = map.get(prodotto); //singola operazione thread safe
        synchronized (lista) {
            if(lista==null || lista.isEmpty())
                return true;
        }
        //nei casi precedenti viene ritornato true perché l'offerta da inserire é la prima e quindi sicuramente la migliore
        Offerta minimoCorrente = lista.getFirst(); //singola operazione thread safe
        return prezzo < minimoCorrente.getPrezzo();
    }

    private void aggiungiOfferta(Offerta o) {
        Map<String, List<Offerta>> map;
        synchronized(dbOfferte) {
            if(!dbOfferte.containsKey(o.getNazione()))
                dbOfferte.put(o.getNazione(), Collections.synchronizedMap(new HashMap<String, List<Offerta>>()));
            map = dbOfferte.get(o.getNazione());
        }

        List<Offerta> lista;
        synchronized(map) {
            if(!map.containsKey(o.getProdotto()))
                map.put(o.getProdotto(), Collections.synchronizedList(new LinkedList<Offerta>()));
            lista = map.get(o.getProdotto());
        }

        synchronized(lista) {
            if(o.getQuantita()==0)
                lista.remove(o);
            else {
                int i=0;
                for(Offerta offerta : lista) {
                    if(offerta.getPrezzo()<o.getPrezzo())
                        i++;
                    else
                        break;
                }
                lista.add(i, o);
            }
        }
    }

    private void aggiungiCliente(InetAddress cliente, String prodotto, String nazione) {
        Map<String, List<InetAddress>> map;
        synchronized(servizioNotifiche) {
            if(!servizioNotifiche.containsKey(nazione))
                servizioNotifiche.put(nazione, Collections.synchronizedMap(new HashMap<String, List<InetAddress>>()));
            map = servizioNotifiche.get(nazione);
        }
        List<InetAddress> lista;
        synchronized(map) {
            if(!map.containsKey(prodotto))
                map.put(prodotto, Collections.synchronizedList(new LinkedList<InetAddress>()));
            lista = map.get(prodotto);
        }
        lista.add(cliente); //operazione singola thread-safe
    }

    private void inviaNotifiche(Offerta o) throws Exception{
        Map<String, List<InetAddress>> map = servizioNotifiche.get(o.getNazione());
        List<InetAddress> lista = map.get(o.getProdotto());
        DatagramSocket socket = new DatagramSocket();
        byte[] buf = o.toString().getBytes();
        synchronized(lista) {
            for(InetAddress cliente : lista) {
                DatagramPacket packet = new DatagramPacket(buf, buf.length, cliente, portaNotifica);
                socket.send(packet);
            }
        }
        socket.close();
    }

    private void invioMcast(Offerta o) throws Exception{
        MulticastSocket socket = new MulticastSocket();
        byte[] buf = o.toString().getBytes();
        InetAddress group = InetAddress.getByName(gAddress);
        DatagramPacket packet = new DatagramPacket(buf, buf.length, group, gPort);
        socket.send(packet);
        socket.close();
    }

    private void riceviRichiesteNegozi() throws Exception{
        ServerSocket server = new ServerSocket(portaNegozi);
        while(true) {
            Socket s = server.accept();
            Thread gestoreNegozio = new Thread(()->{
                try {
                    ObjectInputStream ois = new ObjectInputStream(s.getInputStream());
                    Offerta offerta = (Offerta)ois.readObject();
                    if(verificaOfferta(offerta)) {
                        inviaNotifiche(offerta);
                        invioMcast(offerta);
                    }
                    aggiungiOfferta(offerta);
                    ois.close();
                    s.close();
                }catch(Exception e) {}
            });
            gestoreNegozio.start();
        }
    }

    class GestoreRichiesteClienti extends Thread {
        @Override
        public void run() {
            try {
                ServerSocket server = new ServerSocket(portaClienti);
                while(true) {
                    Socket s = server.accept();
                    Thread gestoreCliente = new Thread(()->{
                        try {
                            BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()));
                            ObjectOutputStream oos = new ObjectOutputStream(s.getOutputStream());
                            String line = br.readLine();
                            String[] parts = line.split("-"); //si suppone che tutti i messaggi abbiano il formato corretto
                            String prodotto = parts[0];
                            String nazione = parts[1];
                            boolean flag = Boolean.parseBoolean(parts[2]);
                            String msg = "";
                            Map<String, List<Offerta>> map = dbOfferte.get(nazione); //thread safe
                            List<Offerta> lista = map.get(prodotto); //thread safe
                            synchronized (lista) {
                                if(lista.isEmpty())
                                    oos.writeObject(msg);
                                else
                                    oos.writeObject(lista.getFirst());
                            }
                            oos.flush();
                            if(flag) {
                                InetAddress cliente = s.getInetAddress();
                                aggiungiCliente(cliente, prodotto, nazione);

                            }
                            oos.close();
                            br.close();
                            s.close();
                        }catch (Exception e) {}
                    });
                    gestoreCliente.start();
                }
            }catch (Exception e) {}
        }
    }

    public void avvia() throws Exception{
        new GestoreRichiesteClienti().start();
        riceviRichiesteNegozi();
    }

    public static void main(String[] args) throws Exception{
        new Server().avvia();
    }
}
