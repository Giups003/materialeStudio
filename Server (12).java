package appello_11_01_2023;
import java.net.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.TimeUnit;

public class Server {

    private static final int portaRichieste = 3000;
    private static final int portaSensori = 4000;

    private static final String gAddress = "230.0.0.1";
    private static final int gPort = 5000;

    private Map<Integer, Misura> misureRegistrate;

    public Server() {
        misureRegistrate = Collections.synchronizedMap(new HashMap<Integer, Misura>());
    }

    class GestoreRichieste extends Thread {
        @Override
        public void run() {
            try {
                ServerSocket server = new ServerSocket(portaRichieste);
                while(true){
                    Socket s = server.accept();
                    Thread gestoreRichiesta = new Thread(()->{
                        try{
                            BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()));
                            ObjectOutputStream oos = new ObjectOutputStream(s.getOutputStream());
                            int id = Integer.parseInt(br.readLine());
                            Misura m = misureRegistrate.get(id); //thread safe
                            oos.writeObject(m);
                            oos.flush();
                            oos.close();
                            br.close();
                            s.close();
                        }catch(Exception e){}
                    });
                    gestoreRichiesta.start();
                }
            }catch(Exception e){}
        }
    }

    class RiceviMisure extends Thread {
        @Override
        public void run() {
            try {
                DatagramSocket socket = new DatagramSocket(portaSensori);
                while(true) {
                    byte[] buf = new byte[1024];
                    DatagramPacket packet = new DatagramPacket(buf, buf.length);
                    socket.receive(packet);
                    ByteArrayInputStream bis = new ByteArrayInputStream(packet.getData(), 0, packet.getLength());
                    ObjectInputStream ois = new ObjectInputStream(bis);
                    Misura m = (Misura)ois.readObject();
                    int id = m.getIdSensore();
                    misureRegistrate.put(id, m); //thread safe
                }
            }catch(Exception e){}
        }
    }

    class NotificaDifettosi extends Thread {
        @Override
        public void run() {
            try{
                MulticastSocket socket = new MulticastSocket();
                InetAddress group = InetAddress.getByName(gAddress);
                long attesa = TimeUnit.MINUTES.toMillis(10);
                while(true) {
                    Thread.sleep(attesa);
                    StringBuilder sb = new StringBuilder();
                    sb.append("ID dei sensori non funzionanti: ");
                    synchronized (misureRegistrate) {
                        for(Map.Entry<Integer, Misura> e : misureRegistrate.entrySet()) {
                            Misura m = e.getValue();
                            Calendar now = Calendar.getInstance();
                            if(now.getTimeInMillis()-m.getTimestamp().getTimeInMillis() >= attesa) {
                                sb.append(m.getIdSensore());
                                sb.append(" ");
                            }
                        }
                    }
                    byte[] buf = sb.toString().getBytes();
                    DatagramPacket packet = new DatagramPacket(buf, buf.length, group, gPort);
                    socket.send(packet);
                }
            }catch(Exception e) {}
        }
    }

    public void avvia() {
        new GestoreRichieste().start();
        new RiceviMisure().start();
        new NotificaDifettosi().start();
    }

    public static void main(String[] args) {
        new Server().avvia();
    }
}
