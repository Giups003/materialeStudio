package it.unical.dimes.reti.usermade.Appello23Giugno2015;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.PrintWriter;
import java.net.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

public class IndexServer {
    public static String getAddress() {
        return address;
    }

    private static String address;
    private static final int ssUDP=3000;
    private static final int clientTCP=4000;
    private Map<String, InetAddress> searchMap;

    public IndexServer(String address){
        this.address = address;
        searchMap = Collections.synchronizedMap(new HashMap<String, InetAddress>());
        init();
    }

    public void init(){
        ServerSocket server = null;
        Socket sTCP = null;
        InetAddress ip = null;
        DatagramSocket dS = null;
        try{
            ip = InetAddress.getByName(address);
            server = new ServerSocket(clientTCP);
            dS = new DatagramSocket(ssUDP);

                new StorageHandler(dS, ip).start();

                new ClientHandler(server, ip).start();

        }catch(IOException e){
            e.printStackTrace();
        }
    }
    class StorageHandler extends Thread{
        private DatagramSocket socket;
        private InetAddress ip;

        public StorageHandler(DatagramSocket socket, InetAddress ip){
            this.socket = socket;
            this.ip = ip;
        }

        public void run(){
            String file = null;
            InetAddress ipSS = null;
            while(true) {
                try {
                    byte[] buf = new byte[256];
                    DatagramPacket dp = new DatagramPacket(buf, buf.length);
                    socket.receive(dp);

                    file = new String(dp.getData());
                    ipSS = socket.getInetAddress();

                    searchMap.put(file, ipSS);

                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }


    }

    class ClientHandler extends Thread{
        private ServerSocket s;
        private Socket client;
        private InetAddress ip;

        public ClientHandler(ServerSocket s, InetAddress ip){
            this.s = s;
            this.ip = ip;
        }

        public void run(){
            while(true) {
                try {
                    client = s.accept();
                    ObjectInputStream ois = new ObjectInputStream(client.getInputStream());
                    File f = (File) ois.readObject();
                    String filename = f.getFilename();
                    LinkedList<String> attr = f.getKeywords();
                    StringBuilder sb = new StringBuilder();
                    sb.append("<");
                    sb.append(filename);
                    sb.append("[");
                    for (String s : attr) {
                        sb.append(",");
                        sb.append(s);
                    }
                    sb.append("]>");

                    String file = sb.toString();

                    InetAddress ss = searchMap.get(file);
                    String response = ss.toString();

                    PrintWriter out = new PrintWriter(client.getOutputStream(), true);
                    out.println(response);

                    client.close();

                } catch (IOException e) {
                    e.printStackTrace();
                } catch (ClassNotFoundException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public static void main(String[] args){
        IndexServer server = new IndexServer("230.0.0.0");
    }
}
