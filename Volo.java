package appello_14_06_2022;
import java.net.*;
import java.io.*;
import java.util.Scanner;

public class Azienda {

    private static final int portaOfferte = 3000;
    private static final String hostname = "localhost";

    private static final int portaAzienda = 5000;

    private String pIva;

    public Offerta generaOfferta() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Inserisci settore lavorativo (es. S1, S2, S3): ");
        String settoreLavorativo = scanner.nextLine();
        System.out.println("Inserisci ruolo: ");
        String ruolo = scanner.nextLine();
        System.out.println("Inserisci tipo (tempo determinato/indeterminato, part-time/full-time): ");
        String tipo = scanner.nextLine();
        System.out.println("Inserisci RAL: ");
        double RAL = scanner.nextDouble();
        scanner.nextLine(); // Consuma il newline rimasto

        return new Offerta(settoreLavorativo, ruolo, tipo, RAL, pIva);
    }

    public void inviaOfferta(Offerta offerta) throws Exception{
        Socket s = new Socket(hostname, portaOfferte);
        ObjectOutputStream oos = new ObjectOutputStream(s.getOutputStream());
        oos.writeObject(offerta);
        oos.flush();

        BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()));
        String id = br.readLine(); // Ricezione dell'ID offerta dal server
        System.out.println("Offerta inviata con ID: " + id);

        oos.close();
        br.close();
        s.close();
    }

    public void riceviCandidature() throws Exception{
        ServerSocket server = new ServerSocket(portaAzienda);
        System.out.println("In attesa di candidature...");
        while(true) {
            Socket s = server.accept();
            Thread t = new Thread(()->{
                try {
                    BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()));
                    String candidatura = br.readLine();
                    String[] parts = candidatura.split("-");
                    System.out.println("ID Offerta: "+parts[0]+"\nCurriculum candidato: "+parts[1]);
                    br.close();
                    s.close();
                }catch(Exception e) {}
            });
            t.start();
        }
    }

    public Azienda(String pIva) {
        this.pIva = pIva;
    }

    public static void main(String[] args) throws Exception{
        Azienda a = new Azienda("123456789");
        Offerta o = a.generaOfferta();
        a.inviaOfferta(o);
        a.riceviCandidature();
    }
}
