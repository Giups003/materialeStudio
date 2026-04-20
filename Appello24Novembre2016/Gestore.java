package it.unical.dimes.reti.usermade.Appello24Novembre2016;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;

public class Gestore {
    private final static int M=5, N=3;
    private final static int portELAB=3000, portCLIENT=2000;
    private HashMap<RisorsaOfferta, InetAddress> offerte;

    public Gestore() {
        offerte = new HashMap<>();
        init();
    }

    private void init() {
        riceviOfferte();
        try{
            ServerSocket socket = new ServerSocket(portCLIENT);
            for(int i=0; i<N; i++){
                Socket client = socket.accept();
                new ClientHandler(client).start();
            }
        }catch(IOException e){
            e.printStackTrace();
        }

    }

    private void riceviOfferte() {
        try{
            System.out.println("Comincio a ricevere offerte.");
            ServerSocket ss = new ServerSocket(portELAB);
            for(int i=0; i<M ; i++){
                Socket client = ss.accept();
                ObjectInputStream ois = new ObjectInputStream(client.getInputStream());
                RisorsaOfferta off = (RisorsaOfferta) ois.readObject();
                System.out.println("Ho ricevuto l'offerta "+off.toString());

                InetAddress elaboratore = client.getInetAddress();

                offerte.put(off, elaboratore);
                client.close();
            }
        }catch(IOException e){
            e.printStackTrace();
        }catch(ClassNotFoundException e){
            e.printStackTrace();
        }
    }

    class ClientHandler extends Thread{
        private Socket client;
        public ClientHandler(Socket client){
            this.client = client;
            System.out.println("Client Handler avviato.");
        }

        public void run(){
            try{

                    ObjectInputStream ois = new ObjectInputStream(client.getInputStream());
                    RisorsaRichiesta rr = (RisorsaRichiesta) ois.readObject();
                    System.out.println("Ho ricevuto "+rr.toString());

                    String res = trovaOfferta(rr);

                    System.out.println("L'elaboratore che soddisfa la richiesta ha indirizzo IP: "+res);

                    PrintWriter pw = new PrintWriter(client.getOutputStream(), true);
                    pw.println(res);
                    System.out.println("Ho inviato il risultato al client. Chiudo il canale.");
                    client.close();

            }catch(IOException e){
                e.printStackTrace();
            }catch(ClassNotFoundException e){
                e.printStackTrace();
            }
        }

        private String trovaOfferta(RisorsaRichiesta rr){
            String tipo = rr.getTipo();
            String des = rr.getDescrizione();

            String res = null;
            for(RisorsaOfferta off : offerte.keySet()){
                if(off.getTipo().equals(tipo) && off.getDescrizione().equals(des)){
                    res = offerte.get(off).toString();
                }
            }
            return res;
        }
    }

    public static void main(String[] args) {
        Gestore g = new Gestore();
    }
}
