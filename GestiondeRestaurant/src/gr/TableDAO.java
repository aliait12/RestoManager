package gr;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TableDAO {

    public List<TableRestau> findAll() throws SQLException {
        List<TableRestau> tables = new ArrayList<>();
        String sql = "SELECT * FROM table_restau";

        try (Connection c = DBConnection.getConnection();
             Statement stmt = c.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                TableRestau t = new TableRestau(
                        rs.getInt("id"),
                        rs.getInt("capacite")
                );
                tables.add(t);
            }
        }
        return tables;
    }

    public TableRestau findById(int id) throws SQLException {
        String sql = "SELECT * FROM table_restau WHERE id=?";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new TableRestau(rs.getInt("id"), rs.getInt("capacite"));
            }
        }
        return null;
    }
}
