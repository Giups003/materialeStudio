

class Book implements Serializable {
	private String ISBN;
	private String Titolo;
	private String Autore;
	private String Genere;
	private double Prezzo;
	
	
	public Book(String ISBN, String Titolo, String Autore, String Genere, double Prezzo) {
		this.ISBN = ISBN;
		this.Titolo = Titolo;
		this.Autore = Autore;
		this.Genere = Genere;
		this.Prezzo = Prezzo;
	}
	
	public String getISBN() {
		return ISBN;
	}
	
	public String getTitolo() {
		return Titolo;
	}
	
	public String getAutore() {
		return Autore;
	}
	
	public String getGenere() {
		return Genere;
	}
	
	public double getPrezzo() {
		return Prezzo;
	}
}

class ListBooks implements Serializable {
	
	private List<Book> listaLibri;
	
	public ListBooks() {
		listaLibri = new LinkedList<Book>();
	}
	
	public void add(Book b) {
		listaLibri.add(b);
	}
	
}

class BookService {
	
	
	private HashMap<String, HashMap<String, List<Book>>> db;
	
	public BookService() {
		db = new HashMap<String, HashMap<String, List<Book>>>();
	}
	
	
	public ListBooks SearchBook(String query) {
		String[] parts = query.split("-");
		String Aut = parts[0];
		String Gen = parts[1];
		double Pre = Double.parseDouble(parts[2]);
		ListBooks result = new ListBooks();
		List<Book> tmp = db.get(Aut).get(Gen);
		for(Book b : tmp) {
			if(b.getPrezzo() < Pre)
				result.add(b);
		}
		return result;
	}
	
	public boolean addBook(Book book) {
		String Aut = book.getAutore();
		String Gen = book.getGenere();
		
		if(!db.containsKey(Aut)) {
			db.put(Aut, new HashMap<String, List<Book>>());
		}
		if(!db.get(Aut).containsKey(Gen)) {
			db.get(Aut).put(Gen, new ArrayList<Book>());
		}
		
		int count = 0;
		String Titolo = book.getTitolo();
		
		for(Entry<String, List<Book>> e : db.get(Aut).entrySet()) {
			List<Book> tmp = e.getValue();
			count += tmp.size();
			for(Book b : tmp) {
				if(b.getTitolo().equals(Titolo))
					return false;
			}
		}
		
		if(count >= 10)
			return false;
		
		db.get(Aut).get(Gen).add(book);
		return true;	
	}
}