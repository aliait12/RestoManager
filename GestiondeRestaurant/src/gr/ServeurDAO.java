package gr;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServeurDAO {

    public List<Serveur> findAll() throws SQLException {
        List<Serveur> serveurs = new ArrayList<>();
        String sql = "SELECT * FROM serveur";

        try (Connection c = DBConnection.getConnection();
             Statement stmt = c.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Serveur s = new Serveur(rs.getInt("id"), rs.getString("nom"));
                serveurs.add(s);
            }
        }
        return serveurs;
    }

    public Serveur findById(int id) throws SQLException {
        String sql = "SELECT * FROM serveur WHERE id=?";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Serveur(rs.getInt("id"), rs.getString("nom"));
            }
        }
        return null;
    }
}
