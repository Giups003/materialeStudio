package it.unical.dimes.reti.usermade.Appello23Gennaio2015;

import java.io.IOException;
import java.net.InetAddress;
import java.util.HashMap;

public class Runner {

        public static void main(String[] args) throws IOException {
            InetAddress host = InetAddress.getByName("localhost");
            new Register(new HashMap<>()).start();
            for (int i = 0; i < 10; i++)
                new Client(host).start();
        }

}
