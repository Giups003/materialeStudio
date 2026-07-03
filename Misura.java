package appello_08_02_2023;

import java.util.*;

public class Concorso {

    private static int progr = 1;

    private int idConcorso;
    private int postiDisponibili;
    private Calendar scadenza;
    private List<String> partecipanti;
    private String nome;

    public Concorso(String nome, int postiDisponibili, Calendar scadenza) {
        this.nome = nome;
        this.postiDisponibili = postiDisponibili;
        this.scadenza = scadenza;
        idConcorso = progr;
        progr++;
        partecipanti = Collections.synchronizedList(new LinkedList<String>());
    }

    public boolean isAttivo() {
        Calendar now = Calendar.getInstance();
        if(now.getTimeInMillis() >= scadenza.getTimeInMillis())
            return false;
        return true;
    }

    public void aggiungiPartecipante(String cf) {
        partecipanti.add(cf);
    }

    public int getIdConcorso() {
        return idConcorso;
    }

    public int getPostiDisponibili() {
        return postiDisponibili;
    }

    public Calendar getScadenza() {
        return scadenza;
    }


    public String getNome() {
        return nome;
    }

    protected List<String> getVincitori() {
        List<String> temp = new LinkedList<>(partecipanti);
        if(postiDisponibili >= temp.size())
            return temp;
        List<String> ret = new LinkedList<String>();
        Random random = new Random();
        for(int i=0; i<postiDisponibili; i++) {
            int index = random.nextInt(temp.size());
            String cf = temp.remove(index);
            ret.add(cf);
        }
        return ret;
    }
}
