//appello 29-03-2022

class Distributore implements Serializable {
	
	private String PartitaIva;
	private String RagioneSociale;
	private String Regione;
	private double PrezzoDiesel;
	private double PrezzoBenzina;
	
	public String getPartitaIva() {
		return PartitaIva;
	}
	
	public String getRagioneSociale() {
		return RagioneSociale;
	}
	
	public String getRegione() {
		return Regione;
	}
	
	public double getPrezzoDiesel() {
		return PrezzoDiesel;
	}
	
	public double getPrezzoBenzina() {
		return prezzoBenzina;
	}
}

public class DistributoriBenzinaService {
	
	private Map<String, List<Distributore>> distributori; //regione -> lista distributori
	
	public DistributoriBenzinaService(Map<String, List<Distributore>> distributori) {
		this.distributori = distributori;
	}
	
	
	public Distributore MinPrezzoBenzina(String regione) {
		Distributore ret = null;
		double prezzoMin = Double.MAX_VALUE;
		List<Distributore> lista = distributori.get(regione);
		for(Distributore d : lista) {
			double prezzo = d.getPrezzoBenzina();
			if(prezzo < prezzoMin) {
				prezzoMin = prezzo;
				ret = d;
			}
		}
		return ret;
	}
	
	public String RegioneMinMediaDiesel() {
		String ret = "";
		double minMedia = Double.MAX_VALUE;
		for(Entry<String, List<Distributore>> e : distributori.entrySet()) {
			String regione = e.getKey();
			List<Distributore> lista = e.getValue();
			if(!lista.isEmpty()) {
				double somma = 0.0;
				for(Distributore d : lista) {
					somma+=d.getPrezzoDiesel();
				}
				double media = somma/lista.size();
				if(media < minMedia) {
					minMedia = media;
					ret = regione;
				}
			}
		}
		
		return ret;
	}
}

