package appello_17_03_2024;
import java.net.*;
import java.io.*;
import java.util.*;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ServerGPT
 *
 * Questa classe è stata generata con l'aiuto di un'intelligenza artificiale.
 * È progettata per gestire stati sensore e notifiche in un contesto multi-threaded.
 */
public class ServerGPT {

    private static final int portaStati = 3000;
    private static final int portaNotifiche = 4000;

    private static AtomicInteger progr = new AtomicInteger(1);

    private Map<Integer, List<StatoSensore>> statiMemorizzati; // id sensore -> lista stati
    private Map<Integer, InetAddress> sensoriRegistrati;

    public ServerGPT() {
        statiMemorizzati = new ConcurrentHashMap<>();
        sensoriRegistrati = new ConcurrentHashMap<>();
        System.out.println("[SERVER] Server inizializzato.");
    }

    private boolean verificaStato(StatoSensore stato) {
        double sommaUmidita = 0.0;
        double sommaTemperature = 0.0;
        int misureTotali = 0;
        int misureSensore = 0;

        System.out.println("[VERIFICA] Inizio verifica stato per il sensore " + stato.getIdSensore());
        for (Map.Entry<Integer, List<StatoSensore>> e : statiMemorizzati.entrySet()) {
            int idSensore = e.getKey();
            List<StatoSensore> lista = e.getValue();

            synchronized (lista) {
                misureTotali += lista.size();
                for (StatoSensore s : lista) {
                    if (idSensore == stato.getIdSensore()) {
                        sommaUmidita += s.getUmiditaSuolo();
                        misureSensore++;
                    }
                    sommaTemperature += s.getTemperaturaAria();
                }
            }
        }

        if (misureTotali == 0 || misureSensore == 0) {
            System.out.println("[VERIFICA] Nessun dato precedente disponibile, accetto lo stato.");
            return true;
        }

        double mediaUmidita = sommaUmidita / misureSensore;
        double mediaTemperature = sommaTemperature / misureTotali;

        boolean condizione1 = stato.getUmiditaSuolo() >= mediaUmidita - (5 / 100.0) * mediaUmidita &&
                stato.getUmiditaSuolo() <= mediaUmidita + (5 / 100.0) * mediaUmidita;

        boolean condizione2 = stato.getTemperaturaAria() >= mediaTemperature - (5 / 100.0) * mediaTemperature &&
                stato.getTemperaturaAria() <= mediaTemperature + (5 / 100.0) * mediaTemperature;

        if (!(condizione1 && condizione2)) {
            System.out.println("[VERIFICA] Stato accettato.");
            return true;
        }

        System.out.println("[VERIFICA] Stato rifiutato.");
        return false;
    }

    private boolean verificaOrario() {
        Calendar now = Calendar.getInstance();
        int ora = now.get(Calendar.HOUR_OF_DAY);
        boolean valido = ora >= 8 && ora < 13;
        System.out.println("[ORARIO] Richiesta ricevuta alle ore " + ora + ": " + (valido ? "Accettata" : "Rifiutata"));
        return valido;
    }

    private void inviaNotifica(StatoSensore stato) throws Exception {
        DatagramSocket socket = new DatagramSocket();
        int idSensore = stato.getIdSensore();
        String msg = stato.toString();
        byte[] buf = msg.getBytes();

        System.out.println("[NOTIFICA] Inizio invio notifiche per lo stato del sensore " + idSensore);
        for (Map.Entry<Integer, InetAddress> e : sensoriRegistrati.entrySet()) {
            if (e.getKey() != idSensore) {
                InetAddress addr = e.getValue();
                DatagramPacket packet = new DatagramPacket(buf, buf.length, addr, portaNotifiche);
                socket.send(packet);
                System.out.println("[NOTIFICA] Notifica inviata a sensore ID: " + e.getKey());
            }
        }

        socket.close();
    }

    class GestoreStati extends Thread {
        @Override
        public void run() {
            try {
                ServerSocket server = new ServerSocket(portaStati);
                System.out.println("[GESTORE STATI] In ascolto sulla porta " + portaStati);
                while (true) {
                    Socket s = server.accept();
                    System.out.println("[GESTORE STATI] Connessione accettata da " + s.getInetAddress());
                    Thread gestoreRicezioneStato = new Thread(() -> {
                        try {
                            ObjectInputStream ois = new ObjectInputStream(s.getInputStream());
                            PrintWriter pw = new PrintWriter(s.getOutputStream(), true);
                            StatoSensore stato = (StatoSensore) ois.readObject();
                            String msg;
                            if (verificaOrario() && verificaStato(stato)) {
                                int idSensore = stato.getIdSensore();
                                statiMemorizzati.putIfAbsent(idSensore, Collections.synchronizedList(new LinkedList<>()));
                                int progressivo = progr.getAndAdd(1);
                                stato.setProgressivo(progressivo);
                                statiMemorizzati.get(idSensore).add(stato);
                                inviaNotifica(stato);
                                msg = "Stato Sensore memorizzato con progressivo " + progressivo;
                                System.out.println("[GESTORE STATI] Stato memorizzato per sensore " + idSensore);
                            } else {
                                msg = "Stato rifiutato.";
                                System.out.println("[GESTORE STATI] Stato rifiutato per sensore " + stato.getIdSensore());
                            }
                            pw.println(msg);
                            pw.close();
                            ois.close();
                            s.close();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    });
                    gestoreRicezioneStato.start();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    class GestoreNotifiche extends Thread {
        @Override
        public void run() {
            try {
                ServerSocket server = new ServerSocket(portaNotifiche);
                System.out.println("[GESTORE NOTIFICHE] In ascolto sulla porta " + portaNotifiche);
                while (true) {
                    Socket s = server.accept();
                    System.out.println("[GESTORE NOTIFICHE] Connessione accettata da " + s.getInetAddress());
                    Thread gestoreRegistrazione = new Thread(() -> {
                        try {
                            BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()));
                            int idSensore = Integer.parseInt(br.readLine());
                            sensoriRegistrati.put(idSensore, s.getInetAddress());
                            System.out.println("[GESTORE NOTIFICHE] Sensore registrato con ID: " + idSensore);
                            br.close();
                            s.close();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    });
                    gestoreRegistrazione.start();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void avvia() {
        new GestoreStati().start();
        new GestoreNotifiche().start();
        System.out.println("[SERVER] Server avviato.");
    }

    public static void main(String[] args) {
        new ServerGPT().avvia();
    }
}

