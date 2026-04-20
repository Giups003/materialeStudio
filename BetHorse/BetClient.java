package it.unical.dimes.reti.usermade.BetHorse;

import java.io.*;
import java.net.*;

public class BetClient {
    private Socket socket;
    private InetAddress groupAddress, serverAddress;
    private int serverPort, clientPort;

    public BetClient(InetAddress groupAddress, InetAddress serverAddress, int serverPort, int clientPort) {
        this.groupAddress = groupAddress;
        this.serverAddress = serverAddress;
        this.serverPort = serverPort;
        this.clientPort = clientPort;
        try{
            socket= new Socket(serverAddress,serverPort);
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public boolean placeBet(int horse, int bet){
        String betString = ""+Integer.toString(horse)+" "+Integer.toString(bet);
        String res="";
        try{
            BufferedReader br= new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter pw= new PrintWriter(socket.getOutputStream(),true);
            pw.println(betString);
            System.out.println("Bet sent");
            res= br.readLine();
        }catch(IOException e){
            e.printStackTrace();
        }
        System.out.println(res);
        return !res.equals("Server closed.");
    }

    public void receiveWinners() {
        try {
            byte[] msg = new byte[256];
            DatagramPacket packet = new DatagramPacket(msg, msg.length);
            MulticastSocket multicastSocket = new MulticastSocket(clientPort);
            multicastSocket.joinGroup(groupAddress);
            multicastSocket.receive(packet);

            String list = new String(packet.getData());
            System.out.println("Winners: "+list.toString());

        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        int serverPort=8001;
        int clientPort=8002;
        try{
            InetAddress groupAddress= InetAddress.getByName("230.0.0.1");
            InetAddress serverAddress= InetAddress.getByName("127.0.0.1");
            BetClient client= new BetClient(groupAddress,serverAddress,serverPort,clientPort);
            int nCavallo= (int) ((Math.random()*12)+1);
            int bet = (int) ((Math.random()*100)+1);
            System.out.println("client sta inviando la scommessa su cavallo numero "+nCavallo+" di importo "+bet);
            if(client.placeBet(nCavallo,bet))
                client.receiveWinners();
        }catch(UnknownHostException e){
            e.printStackTrace();
        }

    }
}
