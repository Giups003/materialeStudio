package it.unical.dimes.reti.usermade.Appello14Luglio2015;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {
    //Il server non è adatto a gestire più connessioni da parte del master in questa implementazione.
    private final static int portServer=5000, portMaster=3000;
    private int id;
    private String address, master, res;
    private InetAddress masterAdd;

    public Server(int id, String address, String master) {
        this.id = id;
        this.address = address;
        this.master = master;
        try{
            masterAdd = InetAddress.getByName(master);
            init();
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    private void init(){
        ServerSocket ss = null;
        try{
            ss = new ServerSocket(portServer);
            while(true){
                Socket client = ss.accept();
                BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
                String line = in.readLine();
                System.out.println("Il master dice: "+line);

                op();

                inviaTerminazione(line);
                client.close();

            }
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    private void inviaTerminazione(String line){
        try{
            Socket client = new Socket(masterAdd, portMaster);
            System.out.println("Mi sono connesso al master sulla porta "+portMaster);
            String msg="";
            PrintWriter pw = new PrintWriter(client.getOutputStream());
            if(res!=null){
                String[] splitted = line.split("_");
                String idProc = splitted[1];
                msg = idProc+"_"+id+"_"+res;
            }
            pw.println(msg);
            System.out.println("Elaborazione completata.");
            client.close();
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    private void op(){
        System.out.println("Operazione eseguita.");
        res = "ok.";

    }

    public static void main(String[] args){
        Server s1 = new Server(0, "127.0.0.5", "127.0.3.1");
        Server s2 = new Server(1, "127.0.1.5", "127.0.3.1");
        Server s3 = new Server(2, "127.0.2.5", "127.0.3.1");
        Server s4 = new Server(3, "127.0.3.5", "127.0.3.1");
        Server s5 = new Server(4, "127.0.4.5", "127.0.3.1");
    }
}
