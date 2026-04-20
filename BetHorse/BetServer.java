package it.unical.dimes.reti.usermade.BetHorse;

import javax.xml.crypto.Data;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.*;
import java.util.Calendar;
import java.util.HashMap;
import java.util.LinkedList;

public class BetServer {
    private HashMap<Integer, Bet> betList;
    private InetAddress serverAddress;
    private int serverPort;
    private Calendar calendar;
    private Accepter acc;
    private Denyer den;

    public BetServer(int server, Calendar deadLine){
        this.serverPort=server;
        this.calendar=deadLine;
        this.betList = new HashMap<>();
        acc = new Accepter(serverPort);
        acc.start();
    }

    class Accepter extends Thread{
        private int port;
        private ServerSocket server;
        private boolean active;


        public Accepter(int port){
            this.port=port;
            this.active=true;

            try{
                server = new ServerSocket(port);
            }catch (IOException e){
                e.printStackTrace();
            }
        }

        public void run(){
            while(active){
                try{

                    System.out.println("Listening on port "+port);
                    Calendar now = Calendar.getInstance();
                    server.setSoTimeout((int)(calendar.getTimeInMillis()-now.getTimeInMillis()));

                    Socket socket = server.accept();

                    BufferedReader br= new BufferedReader(new InputStreamReader(socket.getInputStream()));
                    PrintWriter pw= new PrintWriter(socket.getOutputStream(),true);

                    String line= br.readLine();

                    System.out.println(line);
                    int divider=line.indexOf(" ");
                    int nHorse = Integer.parseInt(line.substring(0,divider));
                    int bet = Integer.parseInt(line.substring(divider+1));
                    InetAddress client = socket.getInetAddress();

                    Bet b = new Bet(nHorse, bet, client);
                    int key= b.getBetId();
                    betList.put(key, b);

                    pw.println("Server is open.");

                    System.out.println("Bet added: "+ b.toString());
                    socket.close();
                    pw.close();
                } catch (SocketTimeoutException ste){
                    active=false;
                    System.out.println("Time is up.");

                }catch(IOException e){
                    e.printStackTrace();
                }
            }
            try{
                server.close();
            }catch (IOException e){
                e.printStackTrace();
            }
        }
    }

    class Denyer extends Thread{
        private int port;
        private ServerSocket server;
        private boolean closed;

        public Denyer(int port){
            this.port=port;
            closed=true;
            try{
                server= new ServerSocket(port);
            }catch (IOException e){
                e.printStackTrace();
            }
        }

        public void run(){
            try{
                while(closed){
                    Socket socket= server.accept();
                    BufferedReader br= new BufferedReader(new InputStreamReader(socket.getInputStream()));
                    PrintWriter pw= new PrintWriter(socket.getOutputStream(),true);
                    pw.print("Server closed.");
                    pw.close();
                    socket.close();
                    System.out.println("Bet refused.");
                }
                server.close();
            }catch(IOException e){
                e.printStackTrace();
            }
        }

        public void reset(){
            closed=false;
        }
    }

    public void acceptBet(){
        try {
            acc.join();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public void refuseBet(){
        den= new Denyer(serverPort);
        den.start();
    }

    public void resetServer(){
        System.out.println("Server reset.");
        den.reset();
    }

    public LinkedList<Bet> checkWinner (int horse){
        LinkedList<Bet> res= new LinkedList<>();
        for(Bet b: betList.values()){
            if(b.getHorse()== horse) res.addLast(b);

        }
        return res;
    }

    public void sendWinnersList(LinkedList<Bet> winners, InetAddress group, int port){
        try{
            MulticastSocket socket= new MulticastSocket();
            byte[] msg = new byte[256];

            StringBuilder list= new StringBuilder();
            int cost=12;
            for(Bet b: winners){
                list.append(b.toString()).append("\n");
            }
            msg=list.toString().getBytes();
            DatagramPacket packet = new DatagramPacket(msg, msg.length, group, port);
            socket.send(packet);

        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public static void main(String[] args){
        int serverPort=8001;
        int clientPort=8002;
        try{

            Calendar limit= Calendar.getInstance();
            limit.add(Calendar.SECOND, 30);
            System.out.println("Server is open.");

            BetServer betServer = new BetServer(serverPort, limit);

            betServer.acceptBet();
            betServer.refuseBet();

            int winner = (int) (Math.random()*12 +1);
            System.out.println("Winner is "+winner);
            LinkedList<Bet> winners = betServer.checkWinner(winner);

            try {
                InetAddress group = InetAddress.getByName("230.0.0.1");
                betServer.sendWinnersList(winners, group, clientPort);
            }catch (IOException e){
                e.printStackTrace();
            }

            Thread.sleep(2000);
            betServer.resetServer();

        }catch (InterruptedException e){
            e.printStackTrace();
        }

    }

}
