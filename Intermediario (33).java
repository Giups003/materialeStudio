package appello_17_03_2024;
import java.net.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Server {

    private static final int portaStati = 3000;
    private static final int portaNotifiche = 4000;

    private static AtomicInteger progr = new AtomicInteger(1);

    private Map<Integer, List<StatoSensore>> statiMemorizzati; //id sensore -> lista stati
    private Map<Integer, InetAddress> sensoriRegistrati;

    public Server() {
        statiMemorizzati = Collections.synchronizedMap(new HashMap<>());
        sensoriRegistrati = Collections.synchronizedMap(new HashMap<>());
    }

    private boolean verificaStato(StatoSensore stato) {
        double sommaUmidita = 0.0;
        double sommaTemperature = 0.0;
        int misureTotali = 0;
        int misureSensore = 0;
        synchronized(statiMemorizzati) {
            for(Map.Entry<Integer, List<StatoSensore>> e : statiMemorizzati.entrySet()) {
                int idSensore = e.getKey();
                List<StatoSensore> lista = e.getValue();
                synchronized(lista) {
                    misureTotali+=lista.size();
                    for(StatoSensore s : lista) {
                        if(idSensore==stato.getIdSensore()) {
                            sommaUmidita+=s.getUmiditaSuolo();
                            misureSensore++;
                        }
                        sommaTemperature+=s.getTemperaturaAria();
                    }
                }
            }
        }
        if(misureTotali==0 || misureSensore==0)
            return true;
        double mediaUmidita = sommaUmidita/misureSensore;
        double mediaTemperature = sommaTemperature/misureTotali;

        boolean condizione1 = stato.getUmiditaSuolo() >= mediaUmidita - (5/100)*mediaUmidita &&
                stato.getUmiditaSuolo() <= mediaUmidita + (5/100)*mediaUmidita;

        boolean condizione2 = stato.getTemperaturaAria() >= mediaTemperature - (5/100)*mediaTemperature &&
                stato.getTemperaturaAria() <= mediaTemperature + (5/100)*mediaTemperature;

        return !(condizione1 && condizione2);
    }

    private boolean verificaOrario() {
        Calendar now = Calendar.getInstance();
        int ora = now.get(Calendar.HOUR_OF_DAY);
        return ora>=8 && ora<13;
    }


    private void inviaNotifica(StatoSensore stato) throws Exception {
        DatagramSocket socket = new DatagramSocket();
        int idSensore = stato.getIdSensore();
        String msg = stato.toString();
        byte[] buf = msg.getBytes();
        synchronized(sensoriRegistrati) {
            for(Map.Entry<Integer, InetAddress> e : sensoriRegistrati.entrySet()) {
                if(e.getKey() != idSensore) {
                    InetAddress addr = e.getValue();
                    DatagramPacket packet = new DatagramPacket(buf, buf.length, addr, portaNotifiche);
                    socket.send(packet);
                }
            }
        }
        socket.close();
    }

    class GestoreStati extends Thread {
        @Override
        public void run() {
            try {
                ServerSocket server = new ServerSocket(portaStati);
                while(true) {
                    Socket s = server.accept();
                    Thread gestoreRicezioneStato = new Thread(()->{
                        try {
                            ObjectInputStream ois = new ObjectInputStream(s.getInputStream());
                            PrintWriter pw = new PrintWriter(s.getOutputStream(), true);
                            StatoSensore stato = (StatoSensore)ois.readObject();
                            String msg = "";
                            if(verificaOrario() && verificaStato(stato)) {
                                int idSensore = stato.getIdSensore();
                                if(!statiMemorizzati.containsKey(idSensore))
                                    statiMemorizzati.put(idSensore, Collections.synchronizedList(new LinkedList<>())); //thread safe
                                int progressivo = progr.getAndAdd(1);
                                stato.setProgressivo(progressivo);
                                List<StatoSensore> lista = statiMemorizzati.get(idSensore); //thread safe
                                lista.add(stato); //thread safe
                                inviaNotifica(stato);
                                msg = "Stato Sensore memorizzato con progressivo "+progressivo;
                            }else {
                                msg = "Trallalerolaaá"; //messaggio di rifiuto "generico" :)
                            }
                            pw.println(msg);
                            pw.close();
                            ois.close();
                            s.close();
                        }catch(Exception e) {}
                    });
                    gestoreRicezioneStato.start();
                }
            }catch(Exception e) {}
        }
    }

    class GestoreNotifiche extends Thread {
        @Override
        public void run() {
            try {
                ServerSocket server = new ServerSocket(portaNotifiche);
                while(true) {
                    Socket s = server.accept();
                    Thread gestoreRegistrazione = new Thread(()->{
                        try {
                            BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()));
                            int idSensore = Integer.parseInt(br.readLine());
                            sensoriRegistrati.put(idSensore, s.getInetAddress()); //thread safe
                            br.close();
                            s.close();
                        }catch(Exception e) {}
                    });
                    gestoreRegistrazione.start();
                }
            }catch(Exception e) {}
        }
    }

    public void avvia() {
        new GestoreStati().start();
        new GestoreNotifiche().start();
    }

    public static void main(String[] args) {
        new Server().avvia();
    }


}
