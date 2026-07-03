// appello 30-01-2018

class Risultato implements Serializable {
	private int idImpianto;
	private int quantita;
	
	public Risultato(int idImpianto, int quantita) {
		this.idImpianto = idImpianto;
		this.quantita = quantita;
	}
	
	public int getIdImpianto() {
		return idImpianto;
	}
	
	public int getQuantita() {
		return quantita;
	}
}

class ImpiantiService {
	
	private Map<String, HashMap<Integer, Risultato>> db;
	
	public ImpiantiService() {
		db = new HashMap<String, HashMap<Integer, Risultato>>();
	}
	
	public void Aggiorna(int idImpianto, String idProdotto, int quantita) {
		if(!db.containsKey(idProdotto)) {
			db.put(idProdotto, new HashMap<Integer, Risultato>());
		}
		HashMap<Integer, Risultato> map = db.get(idProdotto);
		int nuovaQuantita = quantita;
		if(map.containsKey(idImpianto))
			nuovaQuantita+=map.get(idImpianto).getQuantita();
		map.put(idImpianto, new Risultato(idImpianto, nuovaQuantita));
	}
	
	
	public Risultato MaggioreQuantita(String idProdotto) {
		int quantitaMaggiore = Integer.MIN_VALUE;
		if(!db.containsKey(idProdotto))
			return null;
		HashMap<Integer, Risultato> map = db.get(idProdotto);
		Risultato ret = null;
		for(Entry<Integer, Risultato> e : map.entrySet()) {
			Risultato r = e.getValue();
			if(r.getQuantita() > quantitaMaggiore) {
				quantitaMaggiore = r.getQuantita();
				ret = r;
			}
		}
		return ret;
		
		
	}
		
}