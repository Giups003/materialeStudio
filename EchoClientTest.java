package it.unical.dimes.reti.usermade;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class EchoClientTest {
    private static Socket client;
    private static final int port=2222;

    public static void main(String[] args) {
        try{
            client= new Socket("localhost", port);
            BufferedReader br= new BufferedReader(new InputStreamReader(client.getInputStream()));
            PrintWriter pw= new PrintWriter(client.getOutputStream(), true);

            System.out.println("Connessione instaurata su "+port);
            while(true){
                String line = br.readLine();
                if(line != null){
                    System.out.println(line);
                    Scanner sc = new Scanner(System.in);
                    String toSend= sc.nextLine();
                    pw.println(toSend);
                }else{
                    System.out.println("Connessione chiusa correttamente.");
                    break;
                }

            }

            client.close();


        }catch (Exception e){
            e.printStackTrace();
        }
    }
}
