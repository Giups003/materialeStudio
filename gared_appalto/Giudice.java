package it.unical.dimes.reti.usermade.gared_appalto;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.*;
import java.util.LinkedList;

public class Giudice {

    private static final int portaEnte= 2000;
    private static final int portaBroadcast = 3000;
    private static final String indirizzoBroadcast = "230.0.0.1";
    private static final int portaPartecipanti = 4000;
    private static int N;
    private static LinkedList<Offerta> offerte=new LinkedList<>();

    public Giudice(int N) {
        this.N = N;
    }

    public static void main(String[] args){
        ServerSocket socket = null;
        Richiesta req = null;
        try{
            socket = new ServerSocket(portaEnte);
            Socket s = socket.accept();
            ObjectInputStream ois = new ObjectInputStream(s.getInputStream());
            req = (Richiesta) ois.readObject();

            inviaRichiesta(req);
            riceviOfferte();
            Offerta oVincente = trovaVincitore(offerte);
            String vincitore = oVincente.getId_part()+"-"+oVincente.getImporto();
            notifica(vincitore);

            ObjectOutputStream oos = new ObjectOutputStream(s.getOutputStream());
            oos.writeObject(oVincente);



        }catch(IOException | ClassNotFoundException e){
            e.printStackTrace();
        }
    }

    private static Richiesta riceviRichiesta() {
        ServerSocket socket = null;
        Richiesta req = null;
        try{
            socket = new ServerSocket(portaEnte);
            Socket s = socket.accept();
            ObjectInputStream ois = new ObjectInputStream(s.getInputStream());

            req = (Richiesta) ois.readObject();
            socket.close();
        }catch(IOException e){
            e.printStackTrace();
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }finally{
            return req;
        }
    }

    private static void inviaRichiesta(Richiesta richiesta) throws UnknownHostException {
        InetAddress group = InetAddress.getByName(indirizzoBroadcast);
        MulticastSocket socket = null;

        try{
            socket = new MulticastSocket(portaBroadcast);
            byte[] datagram = new byte[256];

            datagram = richiesta.toString().getBytes();
            DatagramPacket datagramPacket = new DatagramPacket(datagram, datagram.length, group, portaBroadcast);

            socket.send(datagramPacket);
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    private static void riceviOfferte(){
        ServerSocket server = null;
        try{
            server = new ServerSocket(portaPartecipanti);
            server.setSoTimeout(1000*60);
            for(int i = 0; i<N; i++){
                Socket s = server.accept();
                ObjectInputStream ois = new ObjectInputStream(s.getInputStream());
                Offerta off = (Offerta) ois.readObject();
                offerte.add(off);
            }
            server.close();
       }catch(IOException e){
            e.printStackTrace();
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    public static Offerta trovaVincitore(LinkedList<Offerta> offerte){
        Offerta oVincitore = null;
        int max=0;
        for(int i = 0; i<offerte.size(); i++){
            if(offerte.get(i).getImporto()>max){
                max=offerte.get(i).getImporto();
                oVincitore = offerte.get(i);
            }
        }
        return oVincitore;
    }

    private static void notifica(String vincitore) throws UnknownHostException {
        MulticastSocket socket = null;
        ServerSocket server = null;
        InetAddress group = InetAddress.getByName(indirizzoBroadcast);
        try{
            socket = new MulticastSocket(portaPartecipanti);
            byte[] buf = new byte[256];
            buf = vincitore.getBytes();
            DatagramPacket datagram = new DatagramPacket(buf, buf.length, group, portaBroadcast);
            socket.send(datagram);
        }catch (IOException e){
            e.printStackTrace();
        }
    }






}



