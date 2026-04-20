package it.unical.dimes.reti.usermade.Appello14Luglio2015;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.Socket;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Semaphore;

public class Client {
    private final static int portTCP=2000, portUDP=4000;
    private String hostname;
    private Processo process;
    private InetAddress server;
    private final static int k=4;
    private static int ID=0;
    private Semaphore mutex = new Semaphore(1);

    public Client(String hostname) {
        this.hostname = hostname;
        try{
            server = InetAddress.getByName(hostname);
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public void createProcess() throws InterruptedException{
        Random rand = new Random();
        int number = rand.nextInt(k);
        List<String> operazioni = new LinkedList<>();
        for(int i=0; i<=number; i++){
            String s = "op_"+i;
            operazioni.add(s);
        }
        mutex.acquire();
        ID++;
        process = new Processo(operazioni, ID);
        mutex.release();
    }

    public void submitProcess(){
        if(process == null){
            System.out.println("Nessun processo creato.");

        }else{
            try {
                Socket client = new Socket(server, portTCP);
                ObjectOutputStream oos = new ObjectOutputStream(client.getOutputStream());
                oos.writeObject(process);
                System.out.println("Ho inviato il processo "+process.toString()+" al Master Node.");
                client.close();

            }catch(IOException e){
                e.printStackTrace();
            }
        }
    }

    public void waitResults(){
        DatagramSocket ds;
        try{
            ds = new DatagramSocket(portUDP);
            byte[] buf = new byte[256];
            DatagramPacket dp = new DatagramPacket(buf, buf.length);
            ds.receive(dp);
            String msg = new String(dp.getData());
            System.out.println("Il Master Node ha risposto con: "+msg);
            ds.close();

        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public static void main(String[] args) throws InterruptedException{
        Client c1 = new Client("127.0.3.1");
        c1.createProcess();
        c1.submitProcess();
        c1.waitResults();
    }
}
