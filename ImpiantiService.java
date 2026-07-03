//appello 14-07-2015

class Data implements Serializable {
	int Giorno;
	int Mese;
	int Anno;
	//costruttore e getter supposti implementati
	public int hashCode() {
		Random random = new Random();
		return (giorno+mese+anno)*(random.nextInt(100)+1);
	}
}

class ExamsService {
	
	private Map<Integer, Map<String, Integer>> votiEsami; //matricola -> esame -> voto 
	//209559 -> "RETI DI CALCOLATORI" -> 30
	private Map<Data, String> dateEsami; 
	//le mappe si suppongono popolate
	
	public ExamsService() {
		votiEsami = new HashMap<>();
		dateEsami = new HashMap<>();
	}
	
	public int VotoStudente(String esame, Data data, int matricola) {
		int ret = -1;
		if(votiEsami.containsKey(matricola)) {
			Map<String, Integer> map = votiEsami.get(matricola);
			if(map.containsKey(esame)) {
				int voto = map.get(esame);
				ret = voto;
			}
		
		}
		return ret;
	}
	
	public String EsameGiorno(Data data) {
		String ret = "";
		if(dateEsami.containsKey(data)) {
			ret = dateEsami.get(data);
		}
		return ret;
	}
}