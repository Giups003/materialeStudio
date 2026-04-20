package it.unical.dimes.reti.usermade.Appello14Giugno2022;

import javax.xml.crypto.Data;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.Semaphore;

public class Server {

    private static final int aziendaTCPOff=3000, aziendaTCPCand=5000, utenteTCP=4000, utenteMUL=6000;
    private static final String multicastAdd="230.0.0.1";
    private InetAddress group;
    private ServerSocket serverAzienda, serverUtente;
    private Socket socket;

    private static int ID=0;
    private Semaphore mutex = new Semaphore(1);

    private Map<Integer, InetAddress> aziende; //<ID, indirizzo>
    private Map<Integer, Offerta> offerte; //<idOff, Offerta>
    private Map<Integer, Boolean> attive; //<idOff, attivo/non attivo>


    public Server(){
        try{
            aziende = Collections.synchronizedMap(new HashMap<>());
            offerte = Collections.synchronizedMap(new HashMap<>());
            attive = Collections.synchronizedMap(new HashMap<>());
            group = InetAddress.getByName(multicastAdd);
            init();
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public void init(){
        System.out.println("Server avviato.");
        try{
            serverAzienda = new ServerSocket(aziendaTCPOff);

            while(true){
                Socket az = serverAzienda.accept();
                new AziendaHandler(az).start();
            }


        }catch(IOException e){
            e.printStackTrace();
        }
    }

    class AziendaHandler extends Thread{
        private Socket az;
        public AziendaHandler(Socket az){
            this.az = az;
        }

        public void run(){

            try{
                System.out.println("AziendaHandler avviato.");
                ObjectInputStream ois = new ObjectInputStream(az.getInputStream());
                Offerta off = (Offerta) ois.readObject();
                az.setSoTimeout(1000*60*24*30); //timeout per 30gg
                mutex.acquire();
                ID++;
                offerte.put(ID, off);
                aziende.put(ID, az.getInetAddress());
                attive.put(ID, true);
                System.out.println("Offerta memorizzata con ID: "+ID);
                PrintWriter pw = new PrintWriter(az.getOutputStream(), true);
                pw.println(ID);
                mutex.release();

                inviaOfferte();

            }catch(IOException e){
                attive.put(ID, false);
                e.printStackTrace();
            }catch(ClassNotFoundException e){
                e.printStackTrace();
            }catch(InterruptedException e){
                e.printStackTrace();
            }
        }

        private void inviaOfferte(){
            try{
                MulticastSocket mul = new MulticastSocket(utenteMUL);
                System.out.println("Invio l'offerta sul multicast.");
                byte[] buf = new byte[256];
                Offerta off = offerte.get(ID);
                String msg = ID+"_"+ off.getSettore()+"_"+off.getRuolo()+"_"+off.getTipo();
                buf = msg.getBytes();

                DatagramPacket dp = new DatagramPacket(buf, buf.length, group, utenteMUL);
                mul.send(dp);

                System.out.println("Ho inviato l'offerta e chiudo il canale multicast. Attendo candidature.");
                mul.close();

                attendiCandidature();
            }catch(IOException e){
                e.printStackTrace();
            }
        }

        private void attendiCandidature(){
            try{
                serverUtente = new ServerSocket(utenteTCP);
                while(true){
                    Socket ut = serverUtente.accept();
                    new UtenteHandler(ut).start();
                }
            }catch (IOException e){
                e.printStackTrace();
            }
        }

        class UtenteHandler extends Thread{
            private Socket utente;
            public UtenteHandler(Socket utente){
                this.utente = utente;
            }

            public void run(){
                System.out.println("UtenteHandler avviato.");

                try{
                    BufferedReader br = new BufferedReader(new InputStreamReader(utente.getInputStream()));
                    String[] res = br.readLine().split("_");
                    int idOff = Integer.parseInt(res[0]);
                    String cv = res[1];

                    System.out.println("Ho ricevuto la candidatura (id: "+idOff+", cv: "+cv+").");

                    String msg = "";
                    if(!attive.get(idOff)){
                        System.out.println("Offerta scaduta.");
                        msg = "Offerta Scaduta";
                    }else{
                        System.out.println("Offerta valida.");
                        msg = "ok";
                    }
                    InetAddress add = aziende.get(ID);
                    socket = new Socket(add, aziendaTCPCand);
                    PrintWriter pw = new PrintWriter(socket.getOutputStream(), true);
                    pw.println(msg);
                    System.out.println("Ho inviato la risposta all'azienda con ip: "+add);
                    socket.close();

                }catch(IOException e){
                    e.printStackTrace();
                }
            }
        }
    }

    public static void main(String[] args){
        Server server = new Server();
    }




}
