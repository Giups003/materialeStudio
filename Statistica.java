package appello_04_09_2019;
import java.net.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Server {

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

    private static AtomicInteger progr = new AtomicInteger(1);

    private static final int portaPrenotazioni = 3000;
    private static final int portaDisdette = 4000;

    private static final String direzione = "localhost";
    private static final int portaDirezione = 5000;

    private Map<String, Map<String, Integer>> postiDisponibili; //si suppone popolata
    //esame -> medico -> posti

    private Map<Integer, Prenotazione> prenotazioni;

    private Map<String, List<Socket>> coda; //esame -> coda

    public Server(Map<String, String[]> medici) { //esame -> medici
        postiDisponibili = Collections.synchronizedMap(new HashMap<>());
        coda = Collections.synchronizedMap(new HashMap<>());
        for(Map.Entry<String, String[]> e : medici.entrySet()) {
            String esame = e.getKey();
            String[] matricoleMedici = e.getValue();
            postiDisponibili.put(esame, Collections.synchronizedMap(new HashMap<>()));
            Map<String, Integer> map = postiDisponibili.get(esame);
            map.put(matricoleMedici[0], 10);
            map.put(matricoleMedici[1], 10);

            coda.put(esame, Collections.synchronizedList(new LinkedList<>()));
        }
        prenotazioni = Collections.synchronizedMap(new HashMap<>());
    }

    public void riceviPrenotazioni() throws Exception {
        ServerSocket server = new ServerSocket(portaPrenotazioni);
        while(true) {
            Socket s = server.accept();
            Thread gestorePrenotazione = new Thread(()->{
                try {
                    BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()));
                    PrintWriter pw = new PrintWriter(s.getOutputStream(), true);
                    String esame = br.readLine();
                    String msg = "";
                    Calendar now = Calendar.getInstance();
                    int ora = now.get(Calendar.HOUR_OF_DAY);
                    if(ora<8 || ora>=12 || (!postiDisponibili.containsKey(esame))) {
                        msg = "service not available";
                        pw.println(msg);
                        pw.close();
                        br.close();
                        s.close();
                    }else {
                        Map<String, Integer> medici = postiDisponibili.get(esame); //thread safe
                        String medico = "";
                        boolean flag = false;
                        synchronized (medici) {
                            for(Map.Entry<String, Integer> e : medici.entrySet()) {
                                String m = e.getKey();
                                int posti = e.getValue();
                                if(posti > 0) {
                                    flag = true;
                                    medico = m;
                                    medici.put(medico, posti-1);
                                    break;
                                }
                            }
                        }
                        if(flag) {
                            int codice = progr.get();
                            progr.addAndGet(1);
                            prenotazioni.put(codice, new Prenotazione(codice, esame, medico)); //thread safe
                            msg = esame+"-"+codice+"-"+medico;
                            pw.println(msg);
                        }else {
                            List<Socket> lista = coda.get(esame);
                            long attesa = TimeUnit.HOURS.toMillis(1);
                            s.setSoTimeout((int)attesa);
                            lista.add(s); //thread safe

                        }
                        pw.close();
                        br.close();
                    }
                }catch(Exception e) {}
            });
            gestorePrenotazione.start();
        }
    }

    class GestoreDisdette extends Thread {
        @Override
        public void run() {
            try{
                ServerSocket server = new ServerSocket(portaDisdette);
                while(true) {
                    Socket s = server.accept();
                    Thread gestoreDisdetta = new Thread(()->{
                        try{
                            BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()));
                            int codice = Integer.parseInt(br.readLine());
                            br.close();
                            s.close();
                            Prenotazione p = null;
                            synchronized(prenotazioni) {
                                if(prenotazioni.containsKey(codice))
                                    p = prenotazioni.remove(codice);
                            }
                            if(p!=null) {
                                String esame = p.esame;
                                String medico = p.medico;
                                List<Socket> lista = coda.get(esame);
                                Socket paziente = null;
                                synchronized(lista) {
                                    if(!lista.isEmpty())
                                        paziente = lista.removeFirst();
                                }
                                if(paziente==null || paziente.isClosed()) {
                                    Map<String, Integer> mediciPosti = postiDisponibili.get(esame);
                                    int posti = mediciPosti.get(medico);
                                    mediciPosti.put(medico, posti+1);
                                    if(paziente!= null) {
                                        lista.remove(paziente);
                                    }
                                }else {
                                    PrintWriter pw = new PrintWriter(paziente.getOutputStream(), true);
                                    int codPrenotazione = progr.get();
                                    progr.addAndGet(1);
                                    String msg = esame+"-"+codPrenotazione+"-"+medico;
                                    pw.println(msg);
                                    pw.close();
                                    paziente.close();
                                }
                            }
                        }catch(Exception e){}
                    });
                    gestoreDisdetta.start();
                }
            }catch(Exception e) {}
        }
    }

    class ServizioStatistiche extends Thread {
        @Override
        public void run() {
            try{
                Calendar deadline = Calendar.getInstance();
                deadline.set(Calendar.HOUR_OF_DAY, 12);
                deadline.set(Calendar.MINUTE, 0);
                deadline.set(Calendar.SECOND, 0);
                deadline.set(Calendar.MILLISECOND, 0);
                Calendar now = Calendar.getInstance();
                long attesa = (deadline.getTimeInMillis() - now.getTimeInMillis());
                Thread.sleep(attesa);
                DatagramSocket socket = new DatagramSocket();
                InetAddress addr = InetAddress.getByName(direzione);
                Set<String> esami = postiDisponibili.keySet(); //thread safe
                for(String esame : esami) {
                    int pazientiPrenotati = 0;
                    int pazientiCoda = 0;
                    Map<String, Integer> map = postiDisponibili.get(esame); //thread safe
                    synchronized(map) {
                        for(Map.Entry<String, Integer> e : map.entrySet()) {
                            pazientiPrenotati+=(10-e.getValue());
                        }
                    }
                    List<Socket> lista = coda.get(esame); //thread safe
                    pazientiCoda += lista.size(); // thread safe
                    Statistica stat = new Statistica(esame, pazientiPrenotati, pazientiCoda);
                    ByteArrayOutputStream bos = new ByteArrayOutputStream();
                    ObjectOutputStream oos = new ObjectOutputStream(bos);
                    oos.writeObject(stat);
                    oos.flush();
                    byte[] buf = bos.toByteArray();
                    oos.close();
                    DatagramPacket packet = new DatagramPacket(buf, buf.length, addr, portaDirezione);
                    socket.send(packet);
                }
            }catch(Exception e) {}
        }
    }


    public void avviaServizi() {
        Thread servizioPrenotazioni = new Thread(() -> {
            try {
                riceviPrenotazioni();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        servizioPrenotazioni.start();

        Thread servizioDisdette = new GestoreDisdette();
        servizioDisdette.start();

        Thread servizioStatistiche = new ServizioStatistiche();
        servizioStatistiche.start();
    }

    public static void main(String[] args) {
        Map<String, String[]> medici = new HashMap<>();
        medici.put("Esame1", new String[]{"Medico1", "Medico2"});
        medici.put("Esame2", new String[]{"Medico3", "Medico4"});

        Server server = new Server(medici);
        server.avviaServizi();
    }





}
