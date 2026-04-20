package it.unical.dimes.reti.usermade.BetHorse;

import java.net.InetAddress;

public class Bet {
    private int betId;
    private int horse;
    private int bet;
    private InetAddress client;
    private static int nextID=0;

    public Bet(int horse, int bet, InetAddress client){
        this.bet=bet;
        this.horse=horse;
        this.client=client;
        nextID++;
        this.betId=nextID;
    }

    public boolean equals(Object o){
        if (! (o instanceof Bet)) return false;
        Bet b = (Bet) o;
        return b.getHorse()==this.getHorse();
    }

    public int getHorse() { return this.horse;}
    public int getBet() {return this.bet;}
    public InetAddress getClient() {return this.client;}
    public int getBetId() {return this.betId;}

    public String toString(){
        return "client "+ client+" placed a bet of "+bet+" on "+horse;
    }


}
