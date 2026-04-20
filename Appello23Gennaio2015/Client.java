package it.unical.dimes.reti.usermade.Appello23Gennaio2015;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.*;
import java.util.HashMap;
import java.util.Scanner;

public class Client extends Thread {
    private final static int porta = 2301;

    private static InetAddress host;

    public Client(InetAddress host) {
        this.host = host;
    }

    public void run() {
        Scanner sc = new Scanner(System.in);
        System.out.println("Inserisci il servizio da ricercare: ");
        String service = sc.nextLine();
        DatagramSocket ds;
        try{
            ds = new DatagramSocket();
            byte[] buf = new byte[256];

            buf = service.getBytes();
            DatagramPacket dp = new DatagramPacket(buf, buf.length, host, porta);
            ds.send(dp);

            byte[] buf2 = new byte[256];
            DatagramPacket dp2 = new DatagramPacket(buf2, buf2.length);
            ds.receive(dp2);
            String msg = new String(dp2.getData());
             if(!msg.equals("unknown service requested")){
                 String[] splitted = msg.split("-");
                 String ip = splitted[0];
                int port = Integer.parseInt(splitted[1]);

                inviaMsg(ip,port);
            }


        }catch(IOException e){
            e.printStackTrace();
        }
    }

    private static void inviaMsg(String ip, int port) {
        try{
            InetAddress host = InetAddress.getByName(ip);

            Socket s = new Socket(host, port);
            PrintWriter pw = new PrintWriter(s.getOutputStream(), true);
            pw.println("Test Message");
            BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()));
            String resp = br.readLine();
            while(resp != null){
                System.out.println(resp);
                resp = br.readLine();
            }

            s.close();
        }catch(IOException e){
            e.printStackTrace();
        }

    }

}


