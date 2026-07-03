package appello_07_02_2024;
import java.net.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

public class Server {

    private static int progrCanzoni = 1;

    private Canzone canzoneCorrente;
    private Semaphore attendi;
    private Semaphore modificaCorrente;
    private Semaphore verificaUltimata;



    private AtomicInteger contatore = new AtomicInteger(0);


    private static final int portaRichieste = 3000;
    private static final int portaNotifiche = 4000;

    private Map<String, List<Canzone>> canzoniRegistrate;

    public Server() {
        canzoniRegistrate = Collections.synchronizedMap(new HashMap<String, List<Canzone>>());
        attendi = new Semaphore(0);
        modificaCorrente = new Semaphore(1);
        verificaUltimata = new Semaphore(0);
    }

    private boolean verificaOrario() {
        Calendar inf = Calendar.getInstance();
        inf.set(Calendar.HOUR_OF_DAY, 8);
        inf.set(Calendar.MINUTE, 0);
        inf.set(Calendar.SECOND, 0);
        Calendar sup = Calendar.getInstance();
        sup.set(Calendar.HOUR_OF_DAY, 13);
        sup.set(Calendar.MINUTE, 0);
        sup.set(Calendar.SECOND, 0);
        Calendar now = Calendar.getInstance();
        if(now.getTimeInMillis() >= inf.getTimeInMillis() && now.getTimeInMillis() <= sup.getTimeInMillis())
            return true;
        return false;
    }

    public void riceviRichieste() throws Exception{
        ServerSocket server = new ServerSocket(portaRichieste);
        while(true) {
            Socket s = server.accept();
            Thread gestoreRichiesta = new Thread(()->{
                try{
                    ObjectInputStream ois = new ObjectInputStream(s.getInputStream());
                    PrintWriter pw = new PrintWriter(s.getOutputStream(), true);
                    //verifica orario
                    if(!verificaOrario()) {
                        pw.println("Richiesta fuori orario");
                        ois.close();
                        pw.close();
                        s.close();
                        return;
                    }
                    Canzone c = (Canzone)ois.readObject();
                    if(verificaCanzone(c)) {
                        c.setId(progrCanzoni);
                        aggiungiCanzone(c);
                        pw.println("Canzone '"+c.getTitolo()+"' memorizzata con id "+progrCanzoni);
                        progrCanzoni++;
                    }
                    ois.close();
                    pw.close();
                    s.close();

                }catch(Exception e){}
            });
            gestoreRichiesta.start();
        }
    }



    private boolean verificaCanzone(Canzone c) {
        //TODO
        return false;
    }

    private void aggiungiCanzone(Canzone c) throws Exception{
        synchronized (canzoniRegistrate) {
            for(String aut : c.getAutori()) {
                if(!canzoniRegistrate.containsKey(aut))
                    canzoniRegistrate.put(aut, Collections.synchronizedList(new LinkedList<Canzone>()));
                List<Canzone> tmp = canzoniRegistrate.get(aut);
                tmp.add(c); //singola operazione thread safe
            }
        }
        modificaCorrente.acquire();
        canzoneCorrente = c;
        attendi.release(contatore.get());
        verificaUltimata.acquire(contatore.get());
        modificaCorrente.release();
    }

    class ServizioNotifica extends Thread {

        @Override
        public void run() {
            try {
                ServerSocket server = new ServerSocket(portaNotifiche);
                while(true) {
                    Socket s = server.accept();
                    Thread gestoreNotifica = new Thread(()->{
                        try {
                            BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()));
                            String msg = br.readLine();
                            InetAddress addr = s.getInetAddress();
                            br.close();
                            s.close();
                            //autore#keyword1,keyword2,...
                            String[] parts = msg.split("#");
                            String autore = parts[0];
                            String[] keywords = parts[1].split(",");
                            boolean flag = false;
                            contatore.incrementAndGet();
                            attendi.acquire();
                            if(canzoneCorrente.getAutori().contains(autore))
                                flag = true;
                            else{
                                for(int i=0; i< keywords.length; i++) {
                                    if(canzoneCorrente.getTag().contains(keywords[i])) {
                                        flag = true;
                                        break;
                                    }
                                }
                            }
                            String risposta="";
                            if(flag) {
                                risposta = canzoneCorrente.getId()+"#"+canzoneCorrente.getTitolo()+"#";
                                for(String aut : canzoneCorrente.getAutori()) {
                                    risposta+=aut+",";
                                }
                            }
                            verificaUltimata.release();

                            if(flag) {
                                DatagramSocket socket = new DatagramSocket();
                                byte[] buf = risposta.getBytes();
                                DatagramPacket packet = new DatagramPacket(buf, buf.length, addr, portaNotifiche);
                                socket.send(packet);
                                socket.close();
                            }

                        }catch(Exception e) {}
                    });
                    gestoreNotifica.start();
                }
            }catch(Exception e) {}
        }
    }

    public static void main(String[] args) {
        Calendar inf = Calendar.getInstance();
        inf.set(Calendar.HOUR_OF_DAY, 8);
        inf.set(Calendar.MINUTE, 0);
        inf.set(Calendar.SECOND, 0);

        System.out.println(inf);

    }

}
