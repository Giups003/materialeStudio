//appello 12-07-2022

public class CatenaService {
	
	private Map<String, Map<String, Integer>> incassi; //citta -> data -> incasso giornaliero
	
	public CatenaService() {
		incassi = new HashMap<>();
	}
	
	
	
	public void IncrementaGuadagni(int cifra, String citta) {
		if(!incassi.containsKey(citta)) {
			incassi.put(citta, new HashMap<String, Integer>());
		}
		String data = DateUtils.getCurrentDay();
		Map<String, Integer> map = incassi.get(citta);
		if(!map.containsKey(data)) {
			map.put(data, cifra);
		}else {
			int incasso = map.get(data);
			incasso+=cifra;
			map.put(data, incasso);
		}
	}
	
	public String MaxGuadagno() {
		String oggi = DateUtils.getCurrentDay();
		String ieri = DateUtils.getPreviousDay(oggi);
		int maxDiff = Integer.MIN_VALUE;
		String ret = "";
		for(Entry<String, Map<String, Integer>> e : incassi.entrySet()) {
			String citta = e.getKey();
			Map<String, Integer> map = e.getValue();
			int incassoOggi = 0;
			int incassoIeri = 0;
			
			if(map.containsKey(oggi))
				incassoOggi+=map.get(oggi);
			
			if(map.containsKey(ieri))
				incassoIeri+=map.get(ieri);
			
			int diff = incassoOggi - incassoIeri;
			if( (incassoOggi>0 || incassoIeri>0) && diff>maxDiff ) {
				maxDiff = diff;
				ret = citta;
			}
		}
		return ret;
	}
}