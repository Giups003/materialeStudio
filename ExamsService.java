//appello 18-03-2021

class Studente implements Serializable {
	
	private String Matricola;
	private String Nome;
	private String Cognome;
	
	public Studente(String Matricola, String Nome, String Cognome) {
		this.Matricola = Matricola;
		this.Nome = Nome;
		this.Cognome = Cognome;
	}
	
	public String getMatricola() {
		return Matricola;
	}
	
	public String getNome() {
		return Nome;
	}
	
	public String getCognome() {
		return Cognome;
	}
	
	public int hashCode() {
		return Matricola.hashCode();
	}
}

class EsamiListType implements Serializable {
	
	private List<String> esami;
	
	public EsamiListType() {
		esami = new LinkedList<>();
	}
	
	public void aggiungi(String codice) {
		esami.add(codice);
	}
	
	public List<String> getEsami() {
		return new LinkedList<String>(esami);
	}
}

class StudentiListType implements Serializable {
	
	private List<Studente> studenti;
	
	public StudentiListType() {
		studenti = new LinkedList<>();
	}
	
	public void aggiungi(Studente studente) {
		studenti.add(studente);
	}
	
	public List<Studente> getStudenti() {
		return new LinkedList<Studente>(studenti);
	}
	
}

class EsamiService {
	
	private Map<Studente, Map<String, Integer>> db; //matricola -> codice -> voto
	
	public EsamiService() {
		db = new HashMap<>(); //si suppone popolata
	}
	
	public EsamiListType EsamiStudente(String matricola) {
		EsamiListType ret = new EsamiListType();
		Studente chiave = new Studente(matricola, "", "");
		if(db.containsKey(chiave)) {
			Map<String, Integer> map = db.get(chiave);
			for(String codice : map.keySet()) {
				ret.aggiungi(codice);
			}
		}
		return ret;
	}
	
	public StudentiListType StudentiPerEsame(String codice, int voto) {
		StudentiListType ret = new StudentiListType();
		for(Entry<Studente, Map<String, Integer>> e : db.entrySet()) {
			Studente studente = e.getKey();
			Map<String, Integer> esamiSostenuti = e.getValue(); //codice -> voto
			if(esamiSostenuti.containsKey(codice)) {
				int votoStudente = esamiSostenuti.get(codice);
				if(votoStudente >= voto)
					ret.aggiungi(studente);
			}
		}
		return ret;
	}
}