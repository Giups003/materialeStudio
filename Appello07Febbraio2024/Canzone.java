package it.unical.dimes.reti.usermade.Appello07Febbraio2024;

import java.io.Serializable;
import java.util.List;

public class Canzone implements Serializable {
    private String titolo;
    private String testo;
    private int id;
    private List<String> tag;

    public List<String> getAutori() {
        return autori;
    }

    public void setAutori(List<String> autori) {
        this.autori = autori;
    }

    public String getTitolo() {
        return titolo;
    }

    public void setTitolo(String titolo) {
        this.titolo = titolo;
    }

    public String getTesto() {
        return testo;
    }

    public void setTesto(String testo) {
        this.testo = testo;
    }

    public List<String> getTag() {
        return tag;
    }

    public void setTag(List<String> tag) {
        this.tag = tag;
    }

    private List<String> autori;

    public Canzone(String titolo, String testo, List<String> tag, List<String> autori) {
        this.titolo = titolo;
        this.testo = testo;
        this.tag = tag;
        this.autori = autori;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getId(){
        return id;
    }

    public String toString(){
        StringBuilder sb = new StringBuilder();
        sb.append(id);
        sb.append("#"+titolo+"#");
        for(String a : autori){
            sb.append(a);
        }
        return sb.toString();
    }


}
