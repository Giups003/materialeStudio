package it.unical.dimes.reti.usermade.Appello04Settembre2019;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.Semaphore;

public class Server {
    private final static int MAX_PAZIENTI=10; //numero max per medico
    private final static int prenotazioneTCP=3000;
    private final static int annullamentoTCP=4000;
    private final static int direzioneUDP=5000;
    private final static int END=20, START=8;

    private static int PREN=0;
    private Semaphore mutex = new Semaphore(1);
    private Semaphore attesa= new Semaphore(0);

    private static ServerSocket serverSocket, cancelSocket;
    private static DatagramSocket datagramSocket;

    private static String hostDir;
    private static String hostname;
    private InetAddress address, addDir;
    private Map<Integer, Integer> coda; //<IdEsame, num client in attesa>
    private Map<Integer, List<Medico>> mediciPerEsame; //<idEsame, (m1, m2)>
    private Map<Integer, Integer> pazientiPerMedico; //<Matricola medico, numPazientiCorrente>
    private Map<Integer, Integer> prenotazioneMedico; //<id prenotazione, mat medico>>

    public Server(String hostname, String hostDir, Map<Integer, List<Medico>> medici,  Map<Integer, Integer> map) {
        this.pazientiPerMedico = Collections.synchronizedMap(map);
        this.coda = Collections.synchronizedMap(new HashMap<>());
        this.prenotazioneMedico = Collections.synchronizedMap(new HashMap<>());
        this.mediciPerEsame =medici;
        this.hostname = hostname;
        this.hostDir = hostDir;
        init();
        try{
            address = InetAddress.getByName(hostname);
            addDir  = InetAddress.getByName(hostDir);
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    private void init(){
        try{

            serverSocket = new ServerSocket( prenotazioneTCP);
            cancelSocket = new ServerSocket(annullamentoTCP);
            while(true){
                Calendar now = Calendar.getInstance();
                System.out.println(now.get(Calendar.HOUR_OF_DAY));

                Socket s = serverSocket.accept();
                if(isWithin(now, END, START)){
                   new PatientHandler(s).start();
                    new CancelHandler().start();
                }
                else{
                    PrintWriter out = new PrintWriter(s.getOutputStream(), true);
                    out.println("service not available");
                    Direzione dir = new Direzione(hostDir);
                    inviaStatistiche();
                }
            }
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    private void inviaStatistiche(){
        try{
            DatagramSocket ds = new DatagramSocket();
            for(Integer id : coda.keySet()){
                List<Medico> medici = mediciPerEsame.get(id);
                int sum=0;
                for(Medico m : medici){
                    sum+=pazientiPerMedico.get(m.getMat());
                }
                Statistica s = new Statistica(id, sum , coda.get(id));
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                ObjectOutputStream oos = new ObjectOutputStream(bos);

                oos.writeObject(s);
                oos.flush();

                byte[] buf = bos.toByteArray();

                DatagramPacket dp = new DatagramPacket(buf, buf.length, addDir, direzioneUDP);
                ds.send(dp);

            }
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    private boolean isWithin(Calendar now, int end, int start){
        return now.get(Calendar.HOUR_OF_DAY)>=start && now.get(Calendar.HOUR_OF_DAY)<=end;
    }

    class PatientHandler extends Thread{
        private Socket socket;
        private boolean assegnato;


        public PatientHandler(Socket socket){
            this.socket = socket;
        }

        public void run(){
            System.out.println("PatientHandler avviato.");

            try{
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                int idEsame = Integer.parseInt(in.readLine());
                PrintWriter out = new PrintWriter(socket.getOutputStream(),true);

                mutex.acquire();
                assegnato = false;
                for(Medico m : mediciPerEsame.get(idEsame)){
                    int pazienti = pazientiPerMedico.get(m.getMat());
                    if(pazienti<MAX_PAZIENTI && !assegnato){
                        PREN++;
                        pazienti++;
                        assegnato=true;
                        String res = idEsame +"-"+ PREN +"-"+ m.getMat();
                        out.println(res);
                        pazientiPerMedico.put(m.getMat(),pazienti);
                        prenotazioneMedico.put(PREN, m.getMat());
                        System.out.println("Assegnato al medico: "+m.getMat());
                    }
                }
                mutex.release();
                if(!assegnato){
                    String res = "posti occupati: vai in coda.";
                    out.println(res);
                    System.out.println(res);
                    mettiInCoda(idEsame);
                }

            }catch(IOException e){
                e.printStackTrace();
            }catch(InterruptedException e){
                e.printStackTrace();
            }
        }

        private void mettiInCoda(int id) throws InterruptedException, IOException {
            mutex.acquire();
            int num = coda.get(id);
            num++;
            coda.put(id, num);
            System.out.println("Client in coda per l'esame: "+id);
            mutex.release();
            attesa.acquire();
            assegnato = false;
            for(Medico m : mediciPerEsame.get(id)) {
                int pazienti = pazientiPerMedico.get(m.getMat());
                if (pazienti < 10 && !assegnato) {
                    PREN++;
                    pazienti++;
                    assegnato = true;
                    String res = id + "-" + PREN + "-" + m.getMat();
                    PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                    out.println(res);
                    pazientiPerMedico.put(m.getMat(), pazienti);
                    prenotazioneMedico.put(PREN, m.getMat());
                    System.out.println("Assegnato al medico: " + m.getMat());
                }
            }
            attesa.release();
        }
    }

    class CancelHandler extends Thread{
        Socket client;

        public CancelHandler(){
            try {
                client = cancelSocket.accept();
            }catch (IOException e){
                e.printStackTrace();
            }
        }

        public void run(){
            try{
                BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
                String res = in.readLine();
                String[] splitted = res.split("-");
                int prenotazione = Integer.parseInt(splitted[0]);
                int id = Integer.parseInt(splitted[1]);
               int num = coda.get(id);
               num--;
               coda.put(id, num);
                mutex.acquire();
                int mat = prenotazioneMedico.get(prenotazione);
                Integer pazienti = pazientiPerMedico.get(mat);
                pazienti--;
                pazientiPerMedico.put(mat, pazienti);
                mutex.release();
                attesa.release();

            }catch(IOException e){
                e.printStackTrace();
            }catch(InterruptedException e){
                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args){
        HashMap<Integer, List<Medico>> medici = new HashMap<>();
        LinkedList<Medico> lista = new LinkedList<>();
        Medico m1 = new Medico(1234);
        Medico m2 = new Medico(5678);
        lista.add(m1);
        lista.add(m2);
        medici.put(1,lista );
        HashMap<Integer, Integer> map = new HashMap<>();
        map.put(m1.getMat(),0);
        map.put(m2.getMat(),1);
        Server server = new Server("127.0.4.1", "127.8.0.1", medici, map);
    }
}
