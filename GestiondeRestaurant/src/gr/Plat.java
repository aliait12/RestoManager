package gr;

public abstract class Plat {
    protected int id;
    protected String nom;
    protected double prix;

    public Plat(int id, String nom, double prix) {
        this.id = id; this.nom = nom; this.prix = prix;
    }
    public void setId(int id) {
		this.id = id;
	}
	public void setNom(String nom) {
		this.nom = nom;
	}
	public void setPrix(double prix) {
		this.prix = prix;
	}
	public int getId() { return id; }
    public String getNom() { return nom; }
    public double getPrix() { return prix; }
    public abstract String getType();
}
