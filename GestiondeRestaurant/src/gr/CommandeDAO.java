package gr;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CommandeDAO {

    public void create(Commande c) throws SQLException {

        String sql = "INSERT INTO commande (id_table, id_serveur, date) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, c.getTable().getId());
            ps.setInt(2, c.getServeur().getId());
            ps.setTimestamp(3, Timestamp.valueOf(c.getDate()));
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) c.setId(rs.getInt(1));
        }

        String sql2 = "INSERT INTO commande_plat (id_commande, id_plat, quantite) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps2 = conn.prepareStatement(sql2)) {

            for (Plat p : c.getPlats()) {
                ps2.setInt(1, c.getId());
                ps2.setInt(2, p.getId());
                ps2.setInt(3, 1);
                ps2.executeUpdate();
            }
        }
    }

    public List<Commande> findAll() throws SQLException {
        List<Commande> commandes = new ArrayList<>();

        String sql = "SELECT c.id, c.id_table, c.date, s.id AS sid, s.nom AS sNom " +
                "FROM commande c JOIN serveur s ON c.id_serveur = s.id";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                int id = rs.getInt("id");
                int idTable = rs.getInt("id_table");
                Timestamp date = rs.getTimestamp("date");

                int idServeur = rs.getInt("sid");
                String nomServeur = rs.getString("sNom");

                TableRestau table = new TableRestau(idTable, 4); // ou charger via TableDAO si tu veux
                Serveur serveur = new Serveur(idServeur, nomServeur);

                Commande c = new Commande(id, table, serveur);
                c.setDate(date.toLocalDateTime());
                c.setPlats(findPlatsByCommandeId(id));

                commandes.add(c);
            }
        }
        return commandes;
    }

    public Commande findById(int idCommande) throws SQLException {
        String sql = "SELECT c.id, c.id_table, c.date, s.id AS sid, s.nom AS sNom " +
                "FROM commande c JOIN serveur s ON c.id_serveur = s.id WHERE c.id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idCommande);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int id = rs.getInt("id");
                int idTable = rs.getInt("id_table");
                Timestamp date = rs.getTimestamp("date");

                int idServeur = rs.getInt("sid");
                String nomServeur = rs.getString("sNom");

                TableRestau table = new TableRestau(idTable, 4);
                Serveur serveur = new Serveur(idServeur, nomServeur);

                Commande c = new Commande(id, table, serveur);
                c.setDate(date.toLocalDateTime());
                c.setPlats(findPlatsByCommandeId(id));
                return c;
            }
        }
        return null;
    }

    private List<Plat> findPlatsByCommandeId(int idCommande) throws SQLException {
        List<Plat> plats = new ArrayList<>();

        String sql = "SELECT p.id, p.nom, p.prix, p.type " +
                "FROM plat p JOIN commande_plat cp ON p.id = cp.id_plat " +
                "WHERE cp.id_commande = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idCommande);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String type = rs.getString("type");
                Plat p = type.equalsIgnoreCase("PRINCIPAL")
                        ? new PlatPrincipal(rs.getInt("id"), rs.getString("nom"), rs.getDouble("prix"))
                        : new Dessert(rs.getInt("id"), rs.getString("nom"), rs.getDouble("prix"));
                plats.add(p);
            }
        }
        return plats;
    }

    public void update(Commande c) throws SQLException {
        String sql = "UPDATE commande SET id_table=?, id_serveur=?, date=? WHERE id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, c.getTable().getId());
            ps.setInt(2, c.getServeur().getId());
            ps.setTimestamp(3, Timestamp.valueOf(c.getDate()));
            ps.setInt(4, c.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int idCommande) throws SQLException {

        String sql1 = "DELETE FROM commande_plat WHERE id_commande=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps1 = conn.prepareStatement(sql1)) {

            ps1.setInt(1, idCommande);
            ps1.executeUpdate();
        }

        String sql2 = "DELETE FROM commande WHERE id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps2 = conn.prepareStatement(sql2)) {

            ps2.setInt(1, idCommande);
            ps2.executeUpdate();
        }
    }
}
