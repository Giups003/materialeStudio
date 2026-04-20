package it.unical.dimes.reti.usermade;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

public class EchoServerTest {
    protected final static int port=2222;
    private static ServerSocket server;
    private static Socket channel;

    public static void main(String[] args) {
        try{
            server= new ServerSocket(port);
            while(true){
                System.out.println(server+" in attesa di connessioni...\n");
                channel= server.accept();
                BufferedReader br= new BufferedReader(new InputStreamReader(channel.getInputStream()));
                PrintWriter pw = new PrintWriter(channel.getOutputStream(), true);

                System.out.println("Connessione instaurata con "+ channel.getInetAddress().toString());
                pw.println("Hi! Press BYE to exit");

                boolean finish=false;
                while(!finish){
                    String line= br.readLine().toUpperCase();
                    if(line.equals("BYE")){
                        finish=true;
                    }
                    else {
                        System.out.println(line);
                        pw.println(line);
                    }
                }
                channel.close();

            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }


}
