package gr;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CommandeDAO {

    public void create(Commande c) throws SQLException {

        // 1️⃣ INSERT INTO commande
        String sql = "INSERT INTO commande (id_table, id_serveur, date) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, c.getTable().getId());
            ps.setInt(2, c.getServeur().getId());
            ps.setTimestamp(3, Timestamp.valueOf(c.getDate()));
            ps.executeUpdate();

            // Récupérer l'id généré
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) c.setId(rs.getInt(1));
        }

        // 2️⃣ INSERT INTO commande_plat
        String sql2 = "INSERT INTO commande_plat (id_commande, id_plat, quantite) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps2 = conn.prepareStatement(sql2)) {

            for (Plat p : c.getPlats()) {

                ps2.setInt(1, c.getId());   // id commande
                ps2.setInt(2, p.getId());   // id plat
                ps2.setInt(3, 1);           // quantite
                ps2.executeUpdate();
            }
        }
    }

    public List<Commande> findAll() throws SQLException {
        List<Commande> commandes = new ArrayList<>();
        String sql = "SELECT * FROM commande";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                int idTable = rs.getInt("id_table");
                int idServeur = rs.getInt("id_serveur");
                Timestamp date = rs.getTimestamp("date");

                TableRestau table = new TableRestau(idTable, 4);
                Serveur serveur = new Serveur(idServeur, "Serveur");

                Commande c = new Commande(id, table, serveur);
                c.setDate(date.toLocalDateTime());

                commandes.add(c);
            }
        }
        return commandes;
    }
}
