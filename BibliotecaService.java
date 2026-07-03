import java.io.Serializable;
import java.util.*;
import javax.jws.WebMethod;
import javax.jws.WebService;

// Classe Polizza
public class Polizza implements Serializable {
    private String codice;
    private double premio;
    private double copertura;

    public Polizza() {}

    public Polizza(String codice, double premio, double copertura) {
        this.codice = codice;
        this.premio = premio;
        this.copertura = copertura;
    }

    public String getCodice() {
        return codice;
    }

    public void setCodice(String codice) {
        this.codice = codice;
    }

    public double getPremio() {
        return premio;
    }

    public void setPremio(double premio) {
        this.premio = premio;
    }

    public double getCopertura() {
        return copertura;
    }

    public void setCopertura(double copertura) {
        this.copertura = copertura;
    }
}

// Classe contenitore ListaPolizze
public class ListPol implements Serializable {
    private List<Polizza> listPol = new ArrayList<>();

    public List<Polizza> getListPol() {
        return listPol;
    }

    public void setListPol(List<Polizza> listPol) {
        this.listPol = listPol;
    }

    public void aggiungiPolizza(Polizza p) {
        listPol.add(p);
    }
}

// Classe Compagnia
public class Compagnia implements Serializable {
    private int codice;
    private String nome;
    private String sede;
    private ListPol polizze = new ListPol();

    public Compagnia() {}

    public Compagnia(int codice, String nome, String sede) {
        this.codice = codice;
        this.nome = nome;
        this.sede = sede;
    }

    public int getCodice() {
        return codice;
    }

    public void setCodice(int codice) {
        this.codice = codice;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getSede() {
        return sede;
    }

    public void setSede(String sede) {
        this.sede = sede;
    }

    public ListPol getPolizze() {
        return polizze;
    }

    public void setPolizze(ListPol polizze) {
        this.polizze = polizze;
    }
}

// Interfaccia del servizio
@WebService
interface AssicurazioniService {
    @WebMethod
    Compagnia minPremioPolizza(String codicePolizza);

    @WebMethod
    double valorePolizze(String nomeCompagnia, String sede);
}

// Implementazione del servizio
@WebService(endpointInterface = "assicurazioni.AssicurazioniService")
public class AssicurazioniServiceImpl implements AssicurazioniService {

    private List<Compagnia> compagnie = new ArrayList<>();

    // Metodo 1: Trova la compagnia con premio minimo per una polizza
    @Override
    public Compagnia minPremioPolizza(String codicePolizza) {
        Compagnia migliore = null;
        double minPremio = Double.MAX_VALUE;
        double maxCopertura = -1;
        int minCodice = Integer.MAX_VALUE;

        for (Compagnia c : compagnie) {
            for (Polizza p : c.getPolizze().getListPol()) {
                if (p.getCodice().equals(codicePolizza)) {
                    if (p.getPremio() < minPremio ||
                        (p.getPremio() == minPremio && p.getCopertura() > maxCopertura) ||
                        (p.getPremio() == minPremio && p.getCopertura() == maxCopertura && c.getCodice() < minCodice)) {
                        minPremio = p.getPremio();
                        maxCopertura = p.getCopertura();
                        minCodice = c.getCodice();
                        migliore = c;
                    }
                }
            }
        }
        return migliore;
    }

    // Metodo 2: Calcola il valore totale delle polizze per nome e sede
    @Override
    public double valorePolizze(String nomeCompagnia, String sede) {
        for (Compagnia c : compagnie) {
            if (c.getNome().equalsIgnoreCase(nomeCompagnia) && c.getSede().equalsIgnoreCase(sede)) {
                return c.getPolizze().getListPol().stream().mapToDouble(Polizza::getPremio).sum();
            }
        }
        return 0.0;
    }

    // Metodo per caricare dati (opzionale per test)
    public void aggiungiCompagnia(Compagnia c) {
        compagnie.add(c);
    }
}
