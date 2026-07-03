//appello 19-06-2023

class InfoBiblioteca implements Serializable{
	
	private String codiceBiblioteca;
	private String isbn;
	private int numPrestiti;
	
	public InfoBiblioteca(String codiceBiblioteca, String isbn, int numPrestiti) {
		this.codBiblioteca = codiceBiblioteca;
		this.isbn = isbn;
		this.numPrestiti = numPrestiti;
	}
	
	public String getCodiceBiblioteca() {
		return codiceBiblioteca;
	}
	
	public String getIsbn() {
		return isbn;
	}
	
	public int getNumPrestiti() {
		return numPrestiti;
	}
	
	
}

class BibliotecaService {
	
	private Map<String, List<String>> bibliotecheProvincia; //provincia -> listaCodiciBiblioteche
	private Map<String, Map<String, List<String>>> prestitiRegistrati; //codBiblioteca -> isbn -> listaCF
	
	public BibliotecaService() {
		bibliotecheProvincia = new HashMap<String, List<String>>(); //si suppone popolata
		prestitiRegistrati = new HashMap<String, Map<String, List<String>>>();
	}
	
	
	public void Prestito(String codiceBiblioteca, String isbn, String codiceFiscale) {
		if(!prestitiRegistrati.containsKey(codiceBiblioteca))
			prestitiRegistrati.put(codiceBiblioteca, new HashMap<String, List<String>>());
		Map map = prestitiRegistrati.get(codiceBiblioteca);
		if(!map.containsKey(isbn))
			map.put(isbn, new LinkedList<String>());
		map.get(isbn).add(codiceFiscale);
	}
	
	
	public InfoBiblioteca Biblioteca(String isbn, String provincia) { //complessita theta(n)
		List<String> biblioteche = bibliotecheProvincia.get(provincia);
		int prestitiMax = Integer.MIN_VALUE;
		String bibliotecaMax="";
		for(String b : biblioteche) { 
			Map map = prestitiRegistrati.get(b); //si suppone che le due mappe siano consistenti
			if(map.containsKey(isbn)) {
				int value = map.get(isbn).size();
				if(value > prestitiMax) {
					prestitiMax = value;
					bibliotecaMax = b;
				}
			}
		}
		return new InfoBiblioteca(bibliotecaMax, isbn, prestitiMax);
	}
}