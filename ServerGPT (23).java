package appello_14_06_2022;

import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Utente {

    private static final String gAddress = "230.0.0.1";
    private static final int gPort = 6000;
    private static final int portaCandidature = 4000;

    public void riceviOfferte() throws Exception {
        MulticastSocket socket = new MulticastSocket(gPort);
        InetAddress group = InetAddress.getByName(gAddress);
        socket.joinGroup(group);

        System.out.println("In attesa di offerte di lavoro...");
        while (true) {
            byte[] buf = new byte[256];
            DatagramPacket packet = new DatagramPacket(buf, buf.length);
            socket.receive(packet);

            String offerta = new String(packet.getData(), 0, packet.getLength());
            System.out.println("Ricevuta offerta: " + offerta);
        }
    }

    public void inviaCandidatura(int id, String curriculum) throws Exception {
        Socket s = new Socket("localhost", portaCandidature);
        PrintWriter pw = new PrintWriter(s.getOutputStream(), true);
        String candidatura = id + "-" + curriculum;
        pw.println(candidatura);

        System.out.println("Candidatura inviata per ID offerta: " + id);
        pw.close();
        s.close();
    }

    public static void main(String[] args) throws Exception {
        Utente u = new Utente();

        // Thread per ricevere offerte in multicast
        Thread riceviOfferte = new Thread(() -> {
            try {
                u.riceviOfferte();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        riceviOfferte.start();

        // Interazione per inviare candidature
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("Inserisci ID offerta per candidarti: ");
            int id = scanner.nextInt();
            scanner.nextLine(); // Consuma il newline rimasto
            System.out.println("Inserisci link al curriculum: ");
            String curriculum = scanner.nextLine();

            u.inviaCandidatura(id, curriculum);
        }
    }
}

