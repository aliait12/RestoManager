package gr;

import java.util.ArrayList;
import java.util.List;

public class Serveur {
    private int id;
    private String nom;
    private List<Commande> commandes = new ArrayList<>();
    public Serveur(int id, String nom) { this.id = id; this.nom = nom; }
    public void ajouterCommande(Commande c) { commandes.add(c); }
    public double getTotalVentes() {
        return commandes.stream().mapToDouble(Commande::getTotal).sum();
    }
    // getters...
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getNom() {
		return nom;
	}
	
	public void setNom(String nom) {
		this.nom = nom;
	}
	public List<Commande> getCommandes() {
		return commandes;
	}
	public void setCommandes(List<Commande> commandes) {
		this.commandes = commandes;
	}
}

