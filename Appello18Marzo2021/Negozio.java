package it.unical.dimes.reti.usermade.Appello18Marzo2021;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.*;
import java.util.Random;

public class Negozio {

    private final static int portTCP=2222, portUDP=3333;
    private String host;
    private InetAddress ip;
    private ServerSocket ss;
    private int id;


    public Negozio(String host, int id) {
        this.host = host;
        this.id=id;
        try{
            ip = InetAddress.getByName(host);
            init();
        }catch (IOException e){
            e.printStackTrace();
        }
    }

    private void init(){
        ss = null;
        try{
            ss = new ServerSocket(portTCP);
            while(true){
                //NOTA: in questa versione il Negozio accetta una sola connessione e poi chiude il canale.
                //Per renderla multithread bisognerebbe creare un ThreadHandler apposito ma non è richiesto dalla traccia
                Socket s = ss.accept();
                System.out.println("Ho ricevuto una richiesta di connessione.");

                BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()));
                String[] splitted = br.readLine().split("_");
                String idProd =(splitted[0]);
                Integer qta = Integer.parseInt(splitted[1]);
                Integer prezzo = Integer.parseInt(splitted[2]);

                Random rand = new Random();
                int newPrice = rand.nextInt(prezzo)+1;

                String res = id+"_"+newPrice;

                PrintWriter pw = new PrintWriter(s.getOutputStream(), true);
                pw.println(res);
                System.out.println("Ho inviato al server la seguente offerta: "+res+".");

                attendi();
            }
        }catch (IOException e){
            e.printStackTrace();
        }
    }

    private void attendi(){
        DatagramSocket ds = null;
        try{
            ds = new DatagramSocket(portUDP);
            byte[] buf = new byte[256];
            DatagramPacket dp = new DatagramPacket(buf, buf.length);
            ds.receive(dp);

            String res = new String(dp.getData());

            System.out.println("Importo totale della giornata: "+res);

        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public static void main(String[] args){
        Negozio n = new Negozio("127.0.2.1", 1);

    }

}
