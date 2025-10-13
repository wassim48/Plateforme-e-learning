package application;

public class Groupe {
	private int Id ;
	private String Libelle;
	
	public Groupe()
	{
		
	}
	public Groupe(int Id,String Libelle)
	{
		this.Id = Id ;
		this.Libelle  = Libelle;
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
	
	
	

}
