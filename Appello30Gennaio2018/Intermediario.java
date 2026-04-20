package it.unical.dimes.reti.usermade.Appello30Gennaio2018;

import java.io.*;
import java.net.*;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

public class Intermediario {
    private static final int clientPort=2345;
    private static final int sellerPort=6789;
    private LinkedList<Venditore> venditori = new LinkedList<>();
    private LinkedList<Risposta> risposte = new LinkedList<>();


    public Intermediario(LinkedList<Venditore> venditori) {
        this.venditori = venditori;
    }

    public LinkedList<Venditore> getVenditori() {
        return venditori;
    }

     public void main(String[] args) {
         Intermediario i = new Intermediario(new LinkedList<Venditore>());
         try {
             ServerSocket server = new ServerSocket(clientPort);

             while(true) {
                 Socket accettaRichiesta = server.accept();
                 RichiestaHandler t = new RichiestaHandler(accettaRichiesta, i.getVenditori());
                 t.start();
             }

         } catch (IOException e) { e.printStackTrace();
         }
    }

    class RichiestaHandler extends Thread {
        private Socket accettaRichiesta;
        private List<Venditore> venditori;
        private List<Risposta> risposte;

        public RichiestaHandler(Socket s, List<Venditore> venditori) {
            this.accettaRichiesta = s;
            this.venditori = venditori;
            this.risposte = Collections.synchronizedList(new LinkedList<Risposta>());
        }

        public synchronized void storeRisposta(Risposta risposta) {
            this.risposte.add(risposta);
        }

        public void run() {
            try{
                ObjectInputStream ois = new ObjectInputStream(accettaRichiesta.getInputStream());
                Richiesta req = (Richiesta) ois.readObject();

                ObjectOutputStream oos = new ObjectOutputStream(accettaRichiesta.getOutputStream());

                for(Venditore v : venditori){
                    DatagramSocket ds = new DatagramSocket();
                    byte[] buf = new byte[256];
                    buf = req.toString().getBytes();
                    ds.setSoTimeout(1000*60);
                    DatagramPacket dp = new DatagramPacket(buf, buf.length, v.getIp(), v.getPort());
                    ds.send(dp);

                    new RispostaHandler(ds, this).start();

                    Risposta minRisp = new Risposta(req.getIdProd(), req.getQuantity(), Integer.MAX_VALUE, -1);
                    for (Risposta r : risposte) {
                        if (r.getPrezzo() < minRisp.getPrezzo()) {
                            minRisp = r;
                        }
                    }
                    ObjectOutputStream objectOutputStream = new ObjectOutputStream(accettaRichiesta.getOutputStream());
                    objectOutputStream.writeObject(minRisp);
                    oos.flush();
                    accettaRichiesta.close();
                }
            }catch(IOException e){
                e.printStackTrace();
            } catch (ClassNotFoundException e) {
                throw new RuntimeException(e);
            }

        }
    }

    class RispostaHandler extends Thread {
        private DatagramSocket ds;
        private RichiestaHandler reqHand;

        public RispostaHandler(DatagramSocket ds, RichiestaHandler reqHand) {
            this.ds= ds;
            this.reqHand = reqHand;
        }


        public void run() {
            try{
                byte[] buf = new byte[256];
                DatagramPacket dp = new DatagramPacket(buf, buf.length);
                ds.receive(dp);

                String risposta = new String(dp.getData());

                String[] splitted = risposta.split(",");
                int idProd = Integer.parseInt(splitted[0]);
                int quantity = Integer.parseInt(splitted[1]);
                int prezzo = Integer.parseInt(splitted[2]);
                int idIntermediario = Integer.parseInt(splitted[3]);

                this.reqHand.storeRisposta(new Risposta(idProd,quantity, prezzo, idIntermediario));

            }catch(IOException e){
                ds.close();
            }

        }
    }







}
