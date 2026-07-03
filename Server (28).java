package appello_15_01_2025;

import java.io.Serializable;

public class RecordClassifica implements Serializable {

    String squadra;
    int punti;
    int goalFatti;
    int goalSubiti;


    public int differenzaReti() {
        return goalFatti-goalSubiti;
    }

}
