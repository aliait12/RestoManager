package gr;

public class Dessert extends Plat {
    public Dessert(int id, String nom, double prix) { super(id, nom, prix); }
    @Override public String getType() { return "DESSERT"; }
}
