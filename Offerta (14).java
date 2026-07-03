package appello_11_07_2019;
import java.net.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.Semaphore;

public class Porto {

    class Arrivo {
        Socket s;
        Calendar timestamp;

        public Arrivo(Socket s, Calendar timestamp) {
            this.s = s;
            this.timestamp = timestamp;
        }
    }

    private static final int portaRichieste = 3000;
    private static final int portaOperatore = 4000;
    private static final int portaNavi = 5000;

    private boolean[] banchine;
    private InetAddress[] operatori;


    private List<Arrivo> codaNaviLunghe;
    private List<Arrivo> codaNaviCorte;

    private Semaphore mutex;

    private Semaphore gestisciCodaNaviLunghe = new Semaphore(0);
    private Semaphore gestisciCodaNaviCorte = new Semaphore(0);

    public Porto(InetAddress[] operatori) {
        banchine = new boolean[10];
        //[0-4] navi corte
        //[5-9] navi lunghe
        this.operatori = operatori;
        for(int i=0; i<banchine.length; i++)
            banchine[i] = true;
        mutex = new Semaphore(1);
        codaNaviLunghe = Collections.synchronizedList(new LinkedList<Arrivo>());
        codaNaviCorte = Collections.synchronizedList(new LinkedList<Arrivo>());
    }

    class GestoreCoda extends Thread {

        int offset;
        Semaphore gestisciCoda;

        public GestoreCoda(int offset) {
            this.offset = offset;
            if(offset==0)
                gestisciCoda = gestisciCodaNaviCorte;
            else
                gestisciCoda = gestisciCodaNaviLunghe;
        }

        @Override
        public void run() {
            try {
                while(true) {
                    gestisciCoda.acquire();
                    
                }
            }catch(Exception e) {}
        }
    }


    private int trovaBanchina(int offset) throws InterruptedException{
        int index = -1;
        mutex.acquire();
        for(int i=0; i<5; i++) {
            if(banchine[i+offset]) {
                index = i+offset;
                banchine[index] = false;
                break;
            }
        }
        mutex.release();
        return index;
    }




    public void riceviRichieste() throws Exception{
        ServerSocket server = new ServerSocket(portaRichieste);
        while(true) {
            Socket s = server.accept();
            Thread gestoreRichiesta = new Thread(()->{
                try{
                    BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()));
                    PrintWriter pw = new PrintWriter(s.getOutputStream(), true);
                    String line = br.readLine();
                    //id-lunghezza-container
                    String[] parts = line.split("-");
                    String idNave = parts[0];
                    int lunghezza = Integer.parseInt(parts[1]);
                    int container = Integer.parseInt(parts[2]);
                    int offset = 0;
                    if(lunghezza > 40)
                        offset+=5;
                    int index = trovaBanchina(offset);
                    if(index==-1) {
                        Calendar now = Calendar.getInstance();
                        if(lunghezza > 40)
                            codaNaviLunghe.add(new Arrivo(s, now));
                        else
                            codaNaviCorte.add(new Arrivo(s, now));
                    }else {
                        pw.println(index);
                        InetAddress operatore = operatori[index];
                        Socket socket = new Socket(operatore, portaOperatore);
                        pw.close();
                        br.close();
                        pw = new PrintWriter(socket.getOutputStream(), true);
                        br = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                        pw.println("Procedi");
                        String risposta = br.readLine();
                        if(risposta.equals("ok")) {
                            mutex.acquire();
                            banchine[index] = true;
                            mutex.release();
                            if(lunghezza > 40)
                                gestisciCodaNaviLunghe.release();
                            else
                                gestisciCodaNaviCorte.release();
                        }

                    }

                }catch(Exception e) {}
            });
            gestoreRichiesta.start();
        }
    }
}
