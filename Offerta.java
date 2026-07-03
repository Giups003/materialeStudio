package appello_04_09_2019;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Classe ServerGPT
 * Questa classe implementa un server per la gestione di prenotazioni in una clinica sanitaria.
 *
 * DISCLAIMER: Questa implementazione è stata generata da un'intelligenza artificiale (IA).
 */
public class ServerGPT {

    class Prenotazione {
        String esame;
        String medico;
        int codice;

        public Prenotazione(int codice, String esame, String medico) {
            this.codice = codice;
            this.esame = esame;
            this.medico = medico;
        }
    }

    private static final int PORTA_PRENOTAZIONI = 3000;
    private static final int PORTA_DISDETTE = 4000;
    private static final String DIREZIONE = "localhost";
    private static final int PORTA_DIREZIONE = 5000;

    private final AtomicInteger progr = new AtomicInteger(1);

    private final Map<String, Map<String, Integer>> postiDisponibili; // esame -> medico -> posti
    private final Map<Integer, Prenotazione> prenotazioni;
    private final Map<String, List<Socket>> coda; // esame -> coda pazienti in attesa

    public ServerGPT(Map<String, String[]> medici) {
        postiDisponibili = Collections.synchronizedMap(new HashMap<>());
        coda = Collections.synchronizedMap(new HashMap<>());
        for (Map.Entry<String, String[]> entry : medici.entrySet()) {
            String esame = entry.getKey();
            String[] matricoleMedici = entry.getValue();

            postiDisponibili.put(esame, Collections.synchronizedMap(new HashMap<>()));
            Map<String, Integer> mediciMap = postiDisponibili.get(esame);
            mediciMap.put(matricoleMedici[0], 10);
            mediciMap.put(matricoleMedici[1], 10);

            coda.put(esame, Collections.synchronizedList(new LinkedList<>()));
        }
        prenotazioni = Collections.synchronizedMap(new HashMap<>());
    }

    public void avviaServizi() {
        new Thread(this::riceviPrenotazioni).start();
        new GestoreDisdette().start();
        new ServizioStatistiche().start();
    }

    private void riceviPrenotazioni() {
        try (ServerSocket server = new ServerSocket(PORTA_PRENOTAZIONI)) {
            while (true) {
                Socket s = server.accept();
                new Thread(() -> gestisciPrenotazione(s)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void gestisciPrenotazione(Socket s) {
        try (
                BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()));
                PrintWriter pw = new PrintWriter(s.getOutputStream(), true);
        ) {
            String esame = br.readLine();
            String msg;
            int ora = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);

            if (ora < 8 || ora >= 12 || !postiDisponibili.containsKey(esame)) {
                msg = "service not available";
                pw.println(msg);
                s.close();
                return;
            }

            Map<String, Integer> medici = postiDisponibili.get(esame);
            String medicoAssegnato = null;
            synchronized (medici) {
                for (Map.Entry<String, Integer> entry : medici.entrySet()) {
                    if (entry.getValue() > 0) {
                        medicoAssegnato = entry.getKey();
                        medici.put(medicoAssegnato, entry.getValue() - 1);
                        break;
                    }
                }
            }

            if (medicoAssegnato != null) {
                int codicePrenotazione = progr.getAndIncrement();
                prenotazioni.put(codicePrenotazione, new Prenotazione(codicePrenotazione, esame, medicoAssegnato));
                msg = esame + "-" + codicePrenotazione + "-" + medicoAssegnato;
                pw.println(msg);
            } else {
                List<Socket> lista = coda.get(esame);
                long attesa = TimeUnit.HOURS.toMillis(1);
                s.setSoTimeout((int) attesa);
                lista.add(s);
            }
        } catch (IOException e) {
            // Ignora eccezioni di I/O per semplicità
        }
    }

    class GestoreDisdette extends Thread {
        @Override
        public void run() {
            try (ServerSocket server = new ServerSocket(PORTA_DISDETTE)) {
                while (true) {
                    Socket s = server.accept();
                    new Thread(() -> gestisciDisdetta(s)).start();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        private void gestisciDisdetta(Socket s) {
            try (
                    BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()))
            ) {
                int codice = Integer.parseInt(br.readLine());
                s.close();

                Prenotazione p = null;
                synchronized (prenotazioni) {
                    if (prenotazioni.containsKey(codice)) {
                        p = prenotazioni.remove(codice);
                    }
                }

                if (p != null) {
                    String esame = p.esame;
                    String medico = p.medico;
                    List<Socket> lista = coda.get(esame);
                    Socket paziente = null;
                    synchronized (lista) {
                        if (!lista.isEmpty())
                            paziente = lista.remove(0);
                    }

                    if (paziente == null || paziente.isClosed()) {
                        Map<String, Integer> mediciPosti = postiDisponibili.get(esame);
                        synchronized (mediciPosti) {
                            mediciPosti.put(medico, mediciPosti.get(medico) + 1);
                        }
                        if (paziente != null) {
                            lista.remove(paziente);
                        }
                    } else {
                        PrintWriter pw = new PrintWriter(paziente.getOutputStream(), true);
                        int nuovoCodice = progr.getAndIncrement();
                        String msg = esame + "-" + nuovoCodice + "-" + medico;
                        pw.println(msg);
                        pw.close();
                        paziente.close();
                    }
                }
            } catch (IOException e) {
                // Ignora eccezioni di I/O per semplicità
            }
        }
    }

    class ServizioStatistiche extends Thread {
        @Override
        public void run() {
            try {
                Calendar deadline = Calendar.getInstance();
                deadline.set(Calendar.HOUR_OF_DAY, 12);
                deadline.set(Calendar.MINUTE, 0);
                deadline.set(Calendar.SECOND, 0);
                deadline.set(Calendar.MILLISECOND, 0);

                long attesa = deadline.getTimeInMillis() - System.currentTimeMillis();
                if (attesa > 0)
                    Thread.sleep(attesa);

                DatagramSocket socket = new DatagramSocket();
                InetAddress addr = InetAddress.getByName(DIREZIONE);

                for (String esame : postiDisponibili.keySet()) {
                    int pazientiPrenotati = 0;
                    int pazientiCoda = 0;

                    Map<String, Integer> mediciMap = postiDisponibili.get(esame);
                    synchronized (mediciMap) {
                        for (int posti : mediciMap.values()) {
                            pazientiPrenotati += (10 - posti);
                        }
                    }

                    List<Socket> lista = coda.get(esame);
                    synchronized (lista) {
                        pazientiCoda = lista.size();
                    }

                    Statistica stat = new Statistica(esame, pazientiPrenotati, pazientiCoda);

                    ByteArrayOutputStream bos = new ByteArrayOutputStream();
                    ObjectOutputStream oos = new ObjectOutputStream(bos);
                    oos.writeObject(stat);
                    oos.flush();
                    byte[] buf = bos.toByteArray();
                    oos.close();

                    DatagramPacket packet = new DatagramPacket(buf, buf.length, addr, PORTA_DIREZIONE);
                    socket.send(packet);
                }
                socket.close();
            } catch (Exception e) {
                // Ignora eccezioni per semplicità
            }
        }
    }

    public static void main(String[] args) {
        Map<String, String[]> medici = new HashMap<>();
        medici.put("Esame1", new String[]{"Medico1", "Medico2"});
        medici.put("Esame2", new String[]{"Medico3", "Medico4"});

        ServerGPT server = new ServerGPT(medici);
        server.avviaServizi();
    }
}
