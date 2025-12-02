package gr;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PlatDAO {

    public void create(Plat p) throws SQLException {
        String sql = "INSERT INTO plat (nom, prix, type) VALUES (?, ?, ?)";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, p.getNom());
            ps.setDouble(2, p.getPrix());
            ps.setString(3, p.getType());
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) p.id = rs.getInt(1);
        }
    }

    public Plat findById(int id) throws SQLException {
        String sql = "SELECT * FROM plat WHERE id = ?";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String type = rs.getString("type");
                if (type.equalsIgnoreCase("PRINCIPAL"))
                    return new PlatPrincipal(rs.getInt("id"), rs.getString("nom"), rs.getDouble("prix"));
                else
                    return new Dessert(rs.getInt("id"), rs.getString("nom"), rs.getDouble("prix"));
            }
        }
        return null;
    }

    public List<Plat> findAll() throws SQLException {
        List<Plat> plats = new ArrayList<>();
        String sql = "SELECT * FROM plat";

        try (Connection c = DBConnection.getConnection();
             Statement stmt = c.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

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

    public void update(Plat p) throws SQLException {
        String sql = "UPDATE plat SET nom=?, prix=?, type=? WHERE id=?";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, p.getNom());
            ps.setDouble(2, p.getPrix());
            ps.setString(3, p.getType());
            ps.setInt(4, p.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM plat WHERE id=?";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
