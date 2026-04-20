package it.unical.dimes.reti.usermade.Appello07Settembre2022;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.net.Socket;

public class Client {
    private static final int portSTART=3000, portMUL=5000, portCONN=4000;
    private String host;
    private InetAddress server, group;
    private final static String mulAdd = "230.0.0.1";
    private int password, id;

    public Client(String host) {
        this.host = host;
        try{
            server = InetAddress.getByName(host);
            group = InetAddress.getByName(mulAdd);
            this.password=-1;
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public void inviaPrenotazione(String categoria){
        String msg = "cat_"+categoria;
        try{
            Socket client = new Socket(server, portSTART);
            PrintWriter pw = new PrintWriter(client.getOutputStream(), true);
            pw.println(msg);
            System.out.println("Ho inviato al server la prenotazione per la categoria: "+categoria);

            BufferedReader br = new BufferedReader(new InputStreamReader(client.getInputStream()));
            String res = br.readLine();
            System.out.println("Il server ha risposto con "+res);
            if(res.equals("ERR_CONNECTION_REFUSED")){
                System.out.println("Connessione fallita.");
            }else{
                String[] splitted = res.split("_");
                password = Integer.parseInt(splitted[1]);
                id = Integer.parseInt(splitted[0]);
                System.out.println("Prenotazione effettuata. Codice: "+password);
            }
            client.close();

        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public void attendiRicevimento(){
        if(password == -1){
            System.out.println("Nessuna prenotazione effettuata.");
        }else{
            try{
                boolean flag = true;
                while(flag) {
                    MulticastSocket ms = new MulticastSocket(portMUL);
                    ms.joinGroup(group);
                    System.out.println("Mi sono iscritto al gruppo multicast.");

                    byte[] buf = new byte[256];
                    DatagramPacket dp = new DatagramPacket(buf, buf.length);
                    ms.receive(dp);
                    String res = new String(dp.getData());
                    String[] splitted = res.split("_");
                    int number = Integer.parseInt(splitted[1]);
                    if (number == id) {
                        System.out.println("E' il mio turno.");
                        ms.close();
                        flag=false;
                        effettuaRicevimento();
                    } else {
                        System.out.println("Non è ancora il mio turno.");
                    }
                }
            }catch(IOException e){
                e.printStackTrace();
            }
        }
    }

    private void effettuaRicevimento(){
        try{
            Socket client = new Socket(server, portCONN);
            System.out.println("Mi sono connesso al server per il ricevimento.");
            PrintWriter pw = new PrintWriter(client.getOutputStream(), true);
            String msg = id+"_"+password;
            pw.println(msg);

            BufferedReader br = new BufferedReader(new InputStreamReader(client.getInputStream()));
            String res = br.readLine();
            System.out.println("Il ricevimento è sul link "+res);
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public static void main(String[] args){
        Client c = new Client("127.0.3.1");
        c.inviaPrenotazione("fiscale");
        c.attendiRicevimento();
    }
}
