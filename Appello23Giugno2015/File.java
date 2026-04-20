package it.unical.dimes.reti.usermade.Appello23Giugno2015;

import java.io.Serializable;
import java.util.LinkedList;

public class File implements Serializable {
    private String filename;
    private LinkedList<String> keywords;

    public File(String f, LinkedList<String> k) {
        this.filename=f;
        this.keywords=k;
    }

    public String getFilename(){
        return this.filename;
    }

    public LinkedList<String> getKeywords(){
        return this.keywords;
    }
}
