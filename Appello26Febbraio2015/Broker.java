package it.unical.dimes.reti.usermade.Appello26Febbraio2015;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.*;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Random;

public class Broker{
    private String host="broker.unical.it";
    private final static int port=2000;
    private LinkedList<String> serverUDP; //coppie <host,UDPport>

    public Broker(LinkedList<String> serverUDP) {
        this.serverUDP = serverUDP;
    }

    public void getRequests() {
        try {
            ServerSocket server = new ServerSocket(port);
            while (true) {
                Socket socketTCP = server.accept();
                new RequestManager(socketTCP, serverUDP).start();
            }
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    class RequestManager extends Thread{
        private Socket socketTCP;
        private LinkedList<String> serverUDP;

        public RequestManager(Socket socketTCP, LinkedList<String> serverUDP) {
            this.socketTCP = socketTCP;
            this.serverUDP = serverUDP;
        }

        public void run() {
            //riceve Richiesta dal Client con TCP

            DatagramSocket ds = null;

            try{
                InetAddress hostTCP = InetAddress.getByName(host);
                    ObjectInputStream input = new ObjectInputStream(socketTCP.getInputStream());
                    Richiesta req = (Richiesta) input.readObject();

                    String msg = convertiRichiesta(req);

                    //invia la Richiesta ad un Server a caso con UDP
                    String serv = scegliServer();
                    String[] splitted = serv.split("-");
                    InetAddress servIP = InetAddress.getByName(splitted[0]);
                    int servPort = Integer.parseInt(splitted[1]);

                    ds = new DatagramSocket();
                    byte[] buf = new byte[256];
                    buf = msg.getBytes();
                    DatagramPacket dp = new DatagramPacket(buf, buf.length, servIP, servPort);
                    ds.send(dp);


            }catch(IOException e){
                e.printStackTrace();
            } catch (ClassNotFoundException e) {
                throw new RuntimeException(e);
            }finally {
                ds.close();
            }
        }

        private String convertiRichiesta(Richiesta req){
            String host = req.getHostname();
            int port = req.getPort();
            int A = req.getA();
            int B = req.getB();

            return host+"-"+port+"-"+A+"-"+B;
        }

        private String scegliServer(){
            Random rand = new Random();
            int index = rand.nextInt(serverUDP.size());
            return serverUDP.get(index);
        }
    }
    public static void main(String[] args){

    }
}
