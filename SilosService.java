//appello 11-07-2023

class PrezzoProdotto implements Serializable {
	private String partitaIva;
	private String nomeOrtaggio;
	private double prezzo;
	
	public String getPartitaIva(){
		return partitaIva;
	}
	
	public String getNomeOrtaggio(){
		return nomeOrtaggio;
	}
	
	public double getPrezzo(){
		return prezzo;
	}
	
	@Override
	public boolean equals(Object o) {
		if(!(o instanceof PrezzoProdotto))
			return false;
		PrezzoProdotto p = (PrezzoProdotto)o;
		return this.nomeOrtaggio.equals(p.nomeOrtaggio) && this.partitaIva.equals(p.partitaIva);
	}
	
	@Override
	public int hashCode(){
		String tmp = nomeOrtaggio+partitaIva;
		return tmp.hashCode();
	}
}

class OrtaggiService {
	
	private Map<String, Map<String, Set<PrezzoProdotto>>> dbOrtaggi;	//ortaggio -> provincia -> lista prezzi
	private Map<String, String> dbGrossisti; //si suppone popolata : pIva -> provincia
	//la mappa dbGrossisti si suppone giá popolata
	
	public OrtaggiService() {
		dbOrtaggi = new HashMap<String, Map<String, Set<PrezzoProdotto>>>();
		dbGrossisti = new HashMap<String, String>();
	}
	
	public void UpdatePrezzo(PrezzoProdotto prezzoProdotto) {
		String nomeOrtaggio = prezzoProdotto.getNomeOrtaggio();
		String provincia = dbGrossisti.get(prezzoProdotto.getPartitaIva());
		if(provincia==null)
			return;
		if(!dbOrtaggi.containsKey(nomeOrtaggio)){
			dbOrtaggi.put(nomeOrtaggio, new HashMap<String, Set<PrezzoProdotto>>());
		}
		Map<String, Set<PrezzoProdotto>> map = dbOrtaggi.get(nomeOrtaggio);
		if(!map.containsKey(provincia)) {
			map.put(provincia, new HashSet<PrezzoProdotto>());
		}
		Set<PrezzoProdotto> set = map.get(provincia);
		set.add(prezzoProdotto);
	}
	
	
	public String MinPrezzoMedio(String ortaggio) {
		Map<String, Set<PrezzoProdotto>> map = dbOrtaggi.get(ortaggio);
		double prezzoMedioMigliore = Double.MAX_VALUE;
		String provinciaMigliore ="";
		if(map==null || map.isEmpty())
			return provinciaMigliore;
		
		for (Entry<String, Set<PrezzoProdotto>> e : map.entrySet()) {
			String provincia = e.getKey();
			Set<PrezzoProdotto> set = e.getValue();
			double somma = 0.0;
			for(PrezzoProdotto p : set) {
				somma+=p.getPrezzo();
			}
			double prezzoMedio;
			if(set.size()==0)
				prezzoMedio = Double.MAX_VALUE;
			else
				prezzoMedio = somma/set.size();
				
			if(prezzoMedio < prezzoMedioMigliore) {
				prezzoMedioMigliore = prezzoMedio;
				provinciaMigliore = provincia;
			}
		}
		
		return provinciaMigliore;
	}
	
}