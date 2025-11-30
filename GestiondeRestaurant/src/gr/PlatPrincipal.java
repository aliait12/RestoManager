package gr;

public class PlatPrincipal extends Plat {
    public PlatPrincipal(int id, String nom, double prix) { super(id, nom, prix); }
    @Override public String getType() { return "PRINCIPAL"; }
}