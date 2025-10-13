package application;

public class Modul {
	private int Id ;
	private String Libelle ;
	private String Description;
	
	
	public Modul() {
		
	}
	public Modul(int id, String libelle, String description) {
		super();
		Id = id;
		Libelle = libelle;
		Description = description;
	}
	public int getId() {
		return Id;
	}
	public void setId(int id) {
		Id = id;
	}
	public String getLibelle() {
		return Libelle;
	}
	public void setLibelle(String libelle) {
		Libelle = libelle;
	}
	public String getDescription() {
		return Description;
	}
	public void setDescription(String description) {
		Description = description;
	}

}
