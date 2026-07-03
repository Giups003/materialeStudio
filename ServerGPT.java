package appello_04_09_2019;

import java.io.*;
import java.net.*;

public class Paziente {
    public static void main(String[] args) {
        try {
            Socket socket = new Socket("localhost", 3000);
            PrintWriter pw = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader br = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            pw.println("Esame1");

            String risposta = br.readLine();
            System.out.println("Risposta del server: " + risposta);

            br.close();
            pw.close();
            socket.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

