//appello 14-06-2022

class Citta implements Serializable {
	
	private String Nome;
	private String Provincia;
	private String Regione;
	
	public Citta(String Nome, String Provincia, String Regione) {
		this.Nome = Nome;
		this.Provincia = Provincia;
		this.Regione = Regione;
	}
	
	public String getNome(){
		return Nome;
	}
	
	public String getProvincia() {
		return Provincia;
	}
	
	public String getRegione() {
		return Regione;
	}
}

class ListCitta implements Serializable {
	
	private List<Citta> listCitta = new LinkedList<Citta>();
	
	public List<Citta> getListCitta {
		return listCitta;
	}
	
	public void aggiungiCitta(Citta c) {
		listCitta.add(c);
	}
}

class TemperaturaService {
	
	private Map<String, Map<String, List<RecordTemperatura>>> db; //si suppone giá popolata
	//regione -> provincia -> lista misurazioni
	
	
	public void aggiungi(Citta c, double TempMin, double TempMax) {
		//si suppone implementato
	}
	
	public TemperaturaService() {
		db = new HashMap<String, Map<String, List<RecordTemperatura>>>();
	}
	
	
	public Citta MaxDiff(String regione, String provincia) {
		if(!db.containsKey(regione))
			return null;
		Map<String, List<RecordTemperatura>> map = db.get(regione);
		if(!map.containsKey(provincia))
			return null;
		List<RecordTemperatura> lista = map.get(provincia);
		Citta ret = null;
		double maxDiff = Double.MIN_VALUE;
		for(RecordTemperatura record : lista) {
			double diff = record.getTemperaturaMassima() - record.getTemperaturaMinima();
			if(diff > maxDiff) {
				maxDiff = diff;
				ret = record.getCitta();
			}
		}
		return ret;
		
	}
	
	public ListCitta Soglia(double T, String regione) {
		ListCitta ret = new ListCitta();
		if(db.containsKey(regione)) {
			Map<String, List<RecordTemperatura>> map = db.get(regione);
			for(Entry<String, List<RecordTemperatura>> e : map.entrySet()) {
				List<RecordTemperatura> lista = e.getValue();
				for(RecordTemperatura record : lista) {
					if(record.getTemperaturaMassima() > T) {
						ret.aggiungiCitta(record.getCitta());
					}
				}
			}
		}
		return ret;
	}
	
	
	class RecordTemperatura {
		private Citta citta;
		private double temperaturaMinima;
		private double temperaturaMassima;
		
		public RecordTemperatura(Citta citta, double temperaturaMinima, double temperaturaMassima) {
			this.citta = citta;
			this.temperaturaMinima = temperaturaMinima;
			this.temperaturaMassima = temperaturaMassima;
		}
		
		public Citta getCitta() {
			return citta;
		}
		
		public double getTemperaturaMinima() {
			return temperaturaMinima;
		}
		
		public double getTemperaturaMassima() {
			return temperaturaMassima;
		}
	}
}