package it.unical.dimes.reti.usermade.Appello20Gennaio2021;

import java.io.*;
import java.net.*;
import java.rmi.ServerError;
import java.util.*;

public class Server {
    private final static int portTCP=3000, portUDP=4000, portMul=5000;
    private final static String multicastIP="230.0.0.1";
    private InetAddress group;

    private Map<Integer, Misura> misurazioni; //<idSensore, misura più recente>
    private List<Integer> nonFunzionanti;

    public Server(){
        try{
            group = InetAddress.getByName(multicastIP);
            misurazioni = Collections.synchronizedMap(new HashMap<>());
            nonFunzionanti = Collections.synchronizedList(new LinkedList<>());
            init();
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    private void init(){
        try {
            new SensorHandler().start();

            ServerSocket serverSocket = new ServerSocket(portTCP);
            while (true) {
                Socket client = serverSocket.accept();
                new ClientHandler(client).start();
            }
        }catch(IOException e){
            e.printStackTrace();
        }

    }

    class ClientHandler extends Thread{
        private Socket socket;
        public ClientHandler(
                Socket client
        ){
            this.socket = client;
            System.out.println("ClientHandler avviato.");
        }

        public void run(){
            try{

                    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                    String[] line = in.readLine().split("_");
                    int id = Integer.parseInt(line[1]);
                    System.out.println("Ho ricevuto una richiesta di elaborazione del sensore "+id);

                    Misura m;
                    if(!misurazioni.containsKey(id)){
                        System.out.println("Nessuna misurazione disponibile.");
                        m = new Misura(-1, -1 , -1);
                    }else{
                        m = misurazioni.get(id);
                        System.out.println("Disponibile misurazione.");
                    }

                    ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
                    oos.writeObject(m);
                    System.out.println("Ho inviato la misurazione al client.");

                    socket.close();

            }catch(IOException e){
                e.printStackTrace();
            }
        }
    }

    class SensorHandler extends Thread{
        private DatagramSocket ds;

        public SensorHandler(){
            System.out.println("SensorHandler avviato.");
        }

        public void run(){
            try{
                while(true){
                    ds = new DatagramSocket(portUDP);
                    byte[] buf = new byte[256];
                    DatagramPacket dp = new DatagramPacket(buf, buf.length);
                    ds.receive(dp);
                    ByteArrayInputStream bais = new ByteArrayInputStream(buf);
                    ObjectInputStream ois = new ObjectInputStream(bais);
                    Misura m = (Misura) ois.readObject();
                    int id = m.getId();
                    System.out.println("Ho ricevuto la misurazione "+m.toString());
                    misurazioni.put(id, m);
                    System.out.println("Ho aggiunto la misurazione.");
                    ds.close();
                    checkExpired();
                }
            }catch(IOException e){
                e.printStackTrace();
            }catch(ClassNotFoundException e){
                e.printStackTrace();
            }
        }

        private void checkExpired(){
            if(!misurazioni.isEmpty()){
                for(Integer id : misurazioni.keySet()){
                    Misura m = misurazioni.get(id);
                    long instance = m.getTimestamp();
                    long now = Calendar.getInstance().getTimeInMillis();
                    if(now-instance > 10*60*1000){
                        nonFunzionanti.add(id);
                    }
                }
            }
            if(!nonFunzionanti.isEmpty()){
                for(Integer id : nonFunzionanti){
                    misurazioni.remove(id);
                }

                System.out.println("Ci sono dei sensori non funzionanti. Lo notifico.");
                try{
                    MulticastSocket ms = new MulticastSocket();
                    byte[] buf = new byte[256];
                    String msg;
                    StringBuilder sb = new StringBuilder();
                    for(Integer id : nonFunzionanti){
                        sb.append(id);
                        sb.append("_");
                    }
                    msg = sb.toString();
                    buf = msg.getBytes();
                    DatagramPacket dp = new DatagramPacket(buf, buf.length, group, portMul);
                    ms.send(dp);
                    System.out.println("Ho inviato "+msg+" sul gruppo multicast. Chiudo il canale.");
                    ms.close();
                }catch(IOException e){
                    e.printStackTrace();
                }
            }else{
                System.out.println("Tutti i sensori funzionano correttamente.");
            }


        }
    }

    public static void main(String[] args){
        Server server = new Server();
    }


}
