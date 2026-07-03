//appello 07-02-2024

class Silos implements Serializable {
	int Codice;
	String Cereale;
	int Quantita;
	String Regione
	//costruttore e metodi getter supposti implementati
}

class ListaSilos implements Serializable {
	List<Silos> silos;
	public ListaSilos() {
		silos = new LinkedList<>();
	}
	public void aggiungi(Silos s) {
		silos.add(s);
	}
}

class SilosService {
	
	private Map<String, Map<String, List<Silos>>> db; // cereale -> regione -> lista silos
	//si suppone popolata
	
	public SilosService() {
		db = new HashMap<>();
	}
	
	public ListSilos QuantitaCereale(String cereale, int quantita) {
		ListSilos ret = new ListSilos();
		if(db.containsKey(cereale)) {
			Map<String, List<Silos>> map = db.get(cereale); //regione -> lista silos
			for(Entry<String, List<Silos>> e : map.entrySet()) {
				List<Silos> lista = e.getValue();
				for(Silos s : lista) {
					if(s.getQuantita() > quantita)
						ret.aggiungi(s);
				}
			}
		}
		return ret;
	}
	
	public ListSilos MaxSilos(String regione) {
		ListSilos ret = new ListSilos();
		for(Entry<String, Map<String, List<Silos>>> e : db.entrySet()) {
			String cereale = e.getKey();
			Map<String, List<Silos>> map = e.getValue(); //regione -> lista silos
			List<Silos> lista = map.get(regione);
			int quantitaMaggiore = Integer.MIN_VALUE;
			Silos silosMigliore = null;
			for(Silos s : lista) {
				if(s.getQuantita() > quantitaMaggiore) {
					quantitaMaggiore = s.getQuantita();
					silosMigliore = s;
				}
			}
			if(silosMigliore != null)
				ret.add(silosMigliore);
		}
		return ret;
	}
}

