package gr;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Commande {
    private int id;
    private TableRestau table;
    private Serveur serveur;
    private List<Plat> plats = new ArrayList<>();
    private LocalDateTime date;

    public Commande(int id, TableRestau table, Serveur serveur) {
        this.id = id;
        this.table = table;
        this.serveur = serveur;
        this.date = LocalDateTime.now();
    }

    public void ajouterPlat(Plat p) {
        plats.add(p);
    }

    public double getTotal() {
        return plats.stream().mapToDouble(Plat::getPrix).sum();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public TableRestau getTable() { return table; }
    public Serveur getServeur() { return serveur; }

    public List<Plat> getPlats() { return plats; }
    public void setPlats(List<Plat> plats) { this.plats = plats; }

    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }
}
