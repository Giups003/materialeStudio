package it.unical.dimes.reti.usermade.Appello23Giugno2015;

import java.io.*;
import java.net.InetAddress;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.LinkedList;

public class Client {
    private LinkedList<StorageServer> storageServers;
    private String file;
    private File attr;
    private static final int ssTCP=2000;
    private static final int isTCP=4000;
    private String ip;

    public Client(String index, String file, File attr, LinkedList<StorageServer> storageServers) {
        this.file = file;
        this.storageServers = storageServers;
        this.attr = attr;
        this.ip = index;
    }

    private void inviaFile(StorageServer s){
        String file = this.file;
        File attr = this.attr;

        //invio con TCP al ss
        Socket client = null;
        try{
            client = new Socket(s.getMyIP(),ssTCP);
            PrintWriter pw = new PrintWriter(client.getOutputStream(), true);
            pw.write(file);

            ObjectOutputStream oos = new ObjectOutputStream(client.getOutputStream());
            oos.writeObject(attr);

            client.close();
        }catch(IOException e){
            e.printStackTrace();
        }

    }

    private void cercaFile(){
        File f = this.attr;

        Socket client = null;

        try{
            client = new Socket(InetAddress.getByName(ip),isTCP);
            ObjectOutputStream oos = new ObjectOutputStream(client.getOutputStream());
            oos.writeObject(f);

            BufferedReader br = new BufferedReader(new InputStreamReader(client.getInputStream()));
            String res = br.readLine();
            while(res!=null){
                res = br.readLine();
            }

            client.close();

        }catch(IOException e){
            e.printStackTrace();
        }

    }

    public static void main(String[] args) throws UnknownHostException {
        IndexServer index = new IndexServer("230.0.0.0");
        LinkedList<StorageServer> servers = new LinkedList<>();
        StorageServer s1 = new StorageServer(index.getAddress(),InetAddress.getByName(""));
        StorageServer s2 = new StorageServer(index.getAddress(),InetAddress.getByName(""));
        StorageServer s3 = new StorageServer(index.getAddress(),InetAddress.getByName(""));

        servers.add(s1);
        servers.add(s2);
        servers.add(s3);

        File f1 = new File("f1", new LinkedList<>());

        Client sender = new Client(index.getAddress(),"f1", f1, servers);
        Client searcher = new Client(index.getAddress(),"f1", f1, servers);

        sender.inviaFile(s1);
        searcher.cercaFile();
    }

}
