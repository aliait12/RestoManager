package gr;

public class TableRestau {
    private int id;
    private int capacite;
    private boolean disponible = true;

    public TableRestau(int id, int capacite) { this.id = id; this.capacite = capacite; }
    public void reserver() throws TableNonDisponibleException {
        if(!disponible) throw new TableNonDisponibleException("Table " + id + " non disponible");
        disponible = false;
    }
    public void liberer() { disponible = true; }
    // getters/setters...
	public int getId() {
		return id;
	}
	@Override
	public String toString() {
		return "Table " + id + " (" + capacite + " places)";
	}
	public void setId(int id) {
		this.id = id;
	}
	public int getCapacite() {
		return capacite;
	}
	public void setCapacite(int capacite) {
		this.capacite = capacite;
	}
	public boolean isDisponible() {
		return disponible;
	}
	public void setDisponible(boolean disponible) {
		this.disponible = disponible;
	}
}

