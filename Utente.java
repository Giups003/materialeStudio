package appello_07_02_2024;

import java.io.Serializable;
import java.util.LinkedList;
import java.util.List;

public class Canzone implements Serializable {

    private String titolo;
    private String testo;
    private List<String> autori;
    private List<String> tag;
    private int id;

    public Canzone(String titolo, String testo) {
        this.titolo = titolo;
        this.testo = testo;
        autori = new LinkedList<String>();
        tag = new LinkedList<String>();
    }

    public void aggiungiTag(String... tag) {
        for(int i=0; i< tag.length; i++)
            this.tag.add(tag[i]);
    }

    public void aggiungiAutori(String... autori) {
        for(int i=0; i< autori.length; i++)
            this.autori.add(autori[i]);
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitolo() {
        return titolo;
    }

    public String getTesto() {
        return testo;
    }

    public List<String> getAutori() {
        return autori;
    }

    public List<String> getTag() {
        return tag;
    }

    public int getId() {
        return id;
    }
}
