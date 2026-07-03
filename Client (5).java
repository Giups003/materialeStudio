package appello_07_09_2022;
import java.net.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static java.util.Calendar.HOUR;

public class Server {

    private static final int portaPrenotazioni = 3000;
    private static final String gAddress = "230.0.0.1";
    private static final int gPort = 5000;
    private static final int portaConferme = 4000;

    private static final int lunghezzaPassword = 16;
    private static final int operazioniMassime = 20;

    private static final String[] categorieOperazioni = {"fiscale", "catasto", "sociale", "scuola"};

    private static AtomicInteger progr;

    private Map<String, Integer> prenotazioniDisponibili;
    private Map<Integer, String> passwordMemorizzate;

    public Server() {
        prenotazioniDisponibili = Collections.synchronizedMap(new HashMap<String, Integer>());
        passwordMemorizzate = Collections.synchronizedMap(new HashMap<Integer, String>());
        progr = new AtomicInteger(1);
    }

    public void avvia() throws Exception{
        new GestorePostiDisponibili().start();
        new RiceviPrenotazioni().start();
        new ProcessaPrenotazioni().start();
    }

    class GestorePostiDisponibili extends Thread {
        @Override
        public void run() {
            try {
                int attesa = (int) TimeUnit.HOURS.toMillis(24);
                while(true) {
                    synchronized (prenotazioniDisponibili) {
                        for(String tipo : categorieOperazioni) {
                            prenotazioniDisponibili.put(tipo, operazioniMassime);
                        }
                    }
                    passwordMemorizzate = Collections.synchronizedMap(new HashMap<Integer, String>());
                    progr.set(1);
                    Thread.sleep(attesa);
                }
            }catch(Exception e) {}
        }
    }

    private String generaPassword() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder(lunghezzaPassword);
        int digit = random.nextInt(10);
        while(digit==0) {
            digit = random.nextInt(10);
        }
        sb.append(digit);
        for(int i=0; i<lunghezzaPassword-1; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }

    private void invioMulticast(int prenotazione) throws Exception{
        MulticastSocket socket = new MulticastSocket();
        InetAddress group = InetAddress.getByName(gAddress);
        String msg = "In lavorazione la prenotazione numero "+prenotazione;
        byte[] buf = msg.getBytes();
        DatagramPacket packet = new DatagramPacket(buf, buf.length, group, gPort);
        socket.send(packet);
        socket.close();
    }

    private boolean verificaOrario() {
        Calendar inf = Calendar.getInstance();
        inf.set(Calendar.HOUR_OF_DAY, 8);
        inf.set(Calendar.MINUTE, 0);
        inf.set(Calendar.SECOND, 0);
        inf.set(Calendar.MILLISECOND, 0);

        Calendar sup = Calendar.getInstance();
        sup.set(Calendar.HOUR_OF_DAY, 9);
        sup.set(Calendar.MINUTE, 0);
        sup.set(Calendar.SECOND, 0);
        sup.set(Calendar.MILLISECOND, 0);

        Calendar now = Calendar.getInstance();

        return now.getTimeInMillis()>=inf.getTimeInMillis() && now.getTimeInMillis()<=sup.getTimeInMillis();
    }

    private int tempoRichieste() {
        Calendar sup = Calendar.getInstance();
        sup.set(Calendar.HOUR_OF_DAY, 9);
        sup.set(Calendar.MINUTE, 0);
        sup.set(Calendar.SECOND, 0);
        sup.set(Calendar.MILLISECOND, 0);

        Calendar now = Calendar.getInstance();

        return (int)(sup.getTimeInMillis()-now.getTimeInMillis());
    }

    private int tempoProcessamento() {
        Calendar sup = Calendar.getInstance();
        sup.set(Calendar.HOUR_OF_DAY, 14);
        sup.set(Calendar.MINUTE, 0);
        sup.set(Calendar.SECOND, 0);
        sup.set(Calendar.MILLISECOND, 0);

        Calendar now = Calendar.getInstance();

        return (int)(sup.getTimeInMillis()-now.getTimeInMillis());
    }

   class RiceviPrenotazioni extends Thread {
        @Override
       public void run() {
            try {
                ServerSocket server = new ServerSocket(portaPrenotazioni);
                while(true) {
                    String msg = "";
                    Socket s = server.accept();
                    BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()));
                    PrintWriter pw = new PrintWriter(s.getOutputStream(), true);
                    String operazioneRichiesta = br.readLine().toLowerCase();
                    //gestione orario
                    boolean flag = verificaOrario();
                    if(!flag) {
                        msg = "Richiesta fuori orario";
                    }else {
                        synchronized (prenotazioniDisponibili) {
                            if(prenotazioniDisponibili.containsKey(operazioneRichiesta)) {
                                int count = prenotazioniDisponibili.get(operazioneRichiesta);
                                if(count > 0) {
                                    int num = progr.get();
                                    String password = generaPassword();
                                    msg = num+"-"+password;
                                    count--;
                                    prenotazioniDisponibili.put(operazioneRichiesta, count);
                                    passwordMemorizzate.put(num, password);
                                    progr.incrementAndGet();
                                }
                            }else {
                                msg = "Tipologia operazione non valida";
                            }
                        }
                    }
                    pw.println(msg);
                    pw.close();
                    br.close();
                    s.close();
                }
            }catch(Exception e) {}
        }
   }



    class ProcessaPrenotazioni extends Thread {
        @Override
        public void run() {
            try{
                Thread.sleep(tempoRichieste());
                ServerSocket server = new ServerSocket(portaConferme);
                server.setSoTimeout(tempoProcessamento());
                int n = progr.get();
                for(int i=1; i<n; i++) {
                    boolean flag = false;
                    invioMulticast(i);
                    Socket s = server.accept();
                    BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()));
                    PrintWriter pw = new PrintWriter(s.getOutputStream(), true);
                    try {
                        s.setSoTimeout(30*1000);
                        String passwordRicevuta = br.readLine();
                        flag = true;
                        String savedPassword = passwordMemorizzate.get(i);
                        if(savedPassword.equals(passwordRicevuta)) {
                            String link = "conferenza"+i+".servizi.unical.it";
                            pw.println(link);
                            Random random = new Random();
                            int minuti = random.nextInt(21)+10;
                            int attesa = (int)TimeUnit.MINUTES.toMillis(minuti);
                            Thread.sleep(attesa);
                        }
                        pw.close();
                        br.close();
                        s.close();
                    }catch(SocketTimeoutException e) {
                        if(!flag) {
                            pw.close();
                            br.close();
                            s.close();
                            continue;
                        }
                    }
                }
             }catch(SocketTimeoutException e) {
                System.out.println("Sportello chiuso");
            }
            catch(Exception e) {}
        }
    }

    public static void main(String[] args) throws Exception{
        Server server = new Server();
        server.avvia();
        int N = 100;
        for(int i=0; i<N; i++) {
            System.out.println(server.generaPassword());
        }

    }
}
