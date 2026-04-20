package it.unical.dimes.reti.usermade.Appello11Luglio2023;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.Semaphore;

public class Server {

    class NazioneProdotto{
        private String nazione;
        private int prodotto;
        public NazioneProdotto(String nazione, int prodotto) {
            this.nazione = nazione;
            this.prodotto = prodotto;
        }
        public String getNazione() {
            return nazione;
        }
        public int getProdotto() {
            return prodotto;
        }

        public boolean equals(Object o){
            if(! (o instanceof NazioneProdotto)) return false;
            NazioneProdotto np = (NazioneProdotto) o;
            if(nazione.equals(np.nazione) && prodotto==np.prodotto) return true;
            return false;
        }
    }

    private final static int negozioTCP=3000, negozioMul=5000, clientTCP=4000, clientUDP=6000;
    private final static String mulAdd="230.0.0.1";


    private Semaphore mutex = new Semaphore(1);
    private Map<String, List<Richiesta>> offerte;//<nazione, offerta>
    private Map<NazioneProdotto, Richiesta> best;
    private Map<NazioneProdotto, List<InetAddress>> clients; //<clientAdd, <Nazione, idProd>>

    private InetAddress group;


    public Server(){
        try{
            group = InetAddress.getByName(mulAdd);

            offerte = Collections.synchronizedMap(new HashMap<>());
            best = Collections.synchronizedMap(new HashMap<>());
            clients = Collections.synchronizedMap(new HashMap<>());
            group = InetAddress.getByName(mulAdd);
            init();
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    private void init(){
        try{
            ServerSocket negServer = new ServerSocket(negozioTCP);
            ServerSocket clientServer = new ServerSocket(clientTCP);

            while(true){
                Socket sNeg = negServer.accept();
                Socket sClient = clientServer.accept();

                new NegozioHandler(sNeg).start();
                new ClientHandler(sClient).start();
            }
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    class NegozioHandler extends Thread{
        private Socket sNeg;

        public NegozioHandler(Socket sNeg){
            this.sNeg = sNeg;
        }

        public void run() {
            try{
                System.out.println("NegozioHandler avviato.");
                ObjectInputStream ois = new ObjectInputStream(sNeg.getInputStream());
                Richiesta r = (Richiesta) ois.readObject();
                if(!offerte.containsKey(r.getNazione())){
                    offerte.put(r.getNazione(), new LinkedList<>());
                }
                if(offerte.get(r.getNazione()).isEmpty()){
                    LinkedList<Richiesta> richieste = new LinkedList<>();
                    richieste.add(r);
                    offerte.put(r.getNazione(), richieste);
                }else{
                    List<Richiesta> richieste = offerte.get(r.getNazione());
                    richieste.add(r);
                    offerte.put(r.getNazione(), richieste);
                }
                Richiesta bestReq = findBest(offerte.get(r.getNazione()));
                NazioneProdotto np2 = new NazioneProdotto(r.getNazione(), r.getCodProd());
                best.put(np2, bestReq);

                System.out.println("Ho ricevuto l'offerta e l'ho memorizzata.");

                if(!(best.get(np2) ==null) && best.get(np2).equals(r)){
                    System.out.println("La nuova offerta è migliore delle precedenti. Lo notifico.");
                    MulticastSocket mul = new MulticastSocket(negozioMul);
                    mul.joinGroup(group);

                    String msg = r.getCodProd()+"_"+r.getPrezzo()+"_"+r.getPiva()+"_"+r.getNazione();
                    byte [] buf = msg.getBytes();

                    DatagramPacket dp = new DatagramPacket(buf, buf.length, group, negozioMul);
                    mul.send(dp);
                    System.out.println("Ho inviato la nuova offerta sul gruppo multicast.");
                    mul.close();

                    System.out.println("ora notifico i client.");
                    System.out.println("NP: naz "+np2.getNazione()+" id "+np2.getProdotto());

                    mutex.acquire();
                    if(clients.containsKey(np2) && !clients.get(np2).isEmpty()){
                        for(InetAddress add : clients.get(np2)){
                            DatagramSocket ds = new DatagramSocket();
                            String off = r.getCodProd()+"_"+r.getPrezzo()+"_"+r.getPiva()+"_"+r.getNazione();
                            byte[] resp = off.getBytes();

                            DatagramPacket data = new DatagramPacket(resp, resp.length, add, clientUDP);
                            ds.send(data);

                            System.out.println("Ho inviato le specifiche.");
                            ds.close();
                        }
                    }else{
                        System.out.println("Nessun cliente abbonato.");
                    }
                    mutex.release();

                }


            }catch(IOException e){
                e.printStackTrace();
            }catch(ClassNotFoundException e){
                e.printStackTrace();
            }catch(InterruptedException e){
                e.printStackTrace();
            }
        }

        private Richiesta findBest(List<Richiesta> richieste){
            Richiesta b = null;
            int min=Integer.MAX_VALUE;

            for(Richiesta r : richieste){
                if(r.getQta()==0) richieste.remove(r);
                else if(r.getPrezzo()<min){
                    min=r.getPrezzo();
                    b = r;
                }
            }
            return b;
        }
    }

    class ClientHandler extends Thread{
        private Socket sClient;

        public ClientHandler(Socket sClient){
            this.sClient = sClient;
        }

        public void run(){
            try{
                BufferedReader in = new BufferedReader(new InputStreamReader(sClient.getInputStream()));
                String msg = in.readLine();

                String[] splitted = msg.split("_");
                int id = Integer.parseInt(splitted[0]);
                String naz = splitted[1];
                String abb = splitted[2];

                if(abb.equals("true")){
                    NazioneProdotto np = new NazioneProdotto(naz, id);
                    System.out.println("NP: naz "+naz+" id "+id);
                    mutex.acquire();
                    if(!clients.containsKey(np)){
                        clients.put(np, new LinkedList<>());
                        List<InetAddress> addList = new LinkedList<>();
                        addList.add(sClient.getInetAddress());
                        clients.put(np, addList);
                        System.out.println("Cliente abbonato 1.");
                    }
                    else if(clients.get(np).isEmpty()){
                        List<InetAddress> addList = new LinkedList<>();
                        addList.add(sClient.getInetAddress());
                        clients.put(np, addList);
                        System.out.println("Cliente abbonato 2.");
                    }else{
                        List<InetAddress> addList = clients.get(np);
                        addList.add(sClient.getInetAddress());
                        clients.put(np, addList);
                        System.out.println("Cliente abbonato 3.");
                    }

                    System.out.println("Ho abbonato l'utente.");
                }
                mutex.release();

                Richiesta r = best.get(new NazioneProdotto(naz, id));
                String res = null;
                if(r==null) res ="";
                else{
                    res = r.getNazione()+"_"+r.getPrezzo()+"_"+r.getCodProd();
                }

                PrintWriter pw = new PrintWriter(sClient.getOutputStream(), true);
                pw.println(res);
                System.out.println("ho inviato l'offerta migliore.");

                sClient.close();
            }catch(IOException e){
                e.printStackTrace();
            }catch(InterruptedException e){
                e.printStackTrace();
            }
        }


    }

    public static void main(String[] args){
        Server s1 = new Server();
    }


}
