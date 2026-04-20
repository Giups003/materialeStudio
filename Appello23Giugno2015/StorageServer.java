package it.unical.dimes.reti.usermade.Appello23Giugno2015;

import java.io.*;
import java.net.*;
import java.util.HashMap;

public class StorageServer {
    private static final int clientTCP=2000;
    private static final int indexUDP=3000;
    private static HashMap<String, File> fileAttributes; //<filename, attributes>
    private static String indexAddress;
    private static InetAddress myIP;

    public StorageServer(String indexAddress, InetAddress myIP){
        fileAttributes = new HashMap<>();
        this.indexAddress = indexAddress;
        this.myIP = myIP;
        start();
    }

    public static InetAddress getMyIP() {
        return myIP;
    }

    public void start(){
        getFiles();
    }

    private void getFiles(){
        ServerSocket serverSocket = null;
        Socket s = null;
        String file=null;
        File attr = null;

        while(true){
            try{
                serverSocket = new ServerSocket(clientTCP);
                s = serverSocket.accept();
                BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
                file = in.readLine();

                while(file != null){
                    file = in.readLine();
                }

                ObjectInputStream ois = new ObjectInputStream(s.getInputStream());
                attr = (File) ois.readObject();

                fileAttributes.put(file, attr);
                sendFiles(attr, indexUDP);

            }catch(IOException e) {
                e.printStackTrace();
            }catch(ClassNotFoundException e){
                e.printStackTrace();
            }
        }

    }

    private static void sendFiles(File file, int indexUDP){
        //invio dati file a IndexServer
        InetAddress add;
        DatagramSocket ds = null;
        try{
            byte[] buf = new byte[256];
            StringBuilder sb = new StringBuilder();
            sb.append("<");
            sb.append(file.getFilename());
            sb.append(",[");
            for(String s : file.getKeywords()){
                sb.append(",");
                sb.append(s);
            }
            sb.append("]>");
            String data = sb.toString(); //stringa del tipo <filename, [k1, k2, ...]>
            buf = data.getBytes();

            add = InetAddress.getByName(indexAddress);
            ds = new DatagramSocket();
            DatagramPacket dp = new DatagramPacket(buf, buf.length, add, indexUDP);
            ds.send(dp);

        }catch(IOException e){
            e.printStackTrace();
        }finally{
            ds.close();
        }


    }

    public static void main(String[] args) throws UnknownHostException{
        new StorageServer("230.0.0.0", InetAddress.getByName("")).start();
    }
}
