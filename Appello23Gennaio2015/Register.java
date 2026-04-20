package it.unical.dimes.reti.usermade.Appello23Gennaio2015;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.util.HashMap;

public class Register extends Thread {
    private HashMap<String, String> triple;
    private final static int port=2301;
    public Register(HashMap<String, String> triple) {
        this.triple = triple;
    }

        public void run(){
            DatagramSocket socket;
            try{
                while(true){
                    socket = new DatagramSocket(port);
                    byte[] buf = new byte[256];
                    DatagramPacket dp =new DatagramPacket(buf, buf.length);
                    socket.receive(dp);
                    String service = new String(dp.getData());

                    String res = find(service);
                    if(res==null){
                        res = "unknown service requested";
                    }
                    byte[] risposta = new byte[256];
                    risposta = res.getBytes();
                    DatagramPacket sendDp = new DatagramPacket(risposta, risposta.length, socket.getInetAddress(), socket.getPort());
                    socket.send(sendDp);
                    socket.close();
                }
            }catch(IOException e){
                e.printStackTrace();
            }
        }

        private String find(String service){
            return triple.get(service);
        }
    }

