package datenbank;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import defaults.Extras;

public class ZugriffMietvertragExtras {

    // Fügt eine Verbindung zwischen Vertrag und Extra hinzu
    public void addMietvertragExtra(int vertragId, int extrasId) {
        String sql = "INSERT INTO mietvertrag_extras (id_vertrage, id_extras) VALUES (?, ?)";
        try (Connection conn = Supabaseverbindung.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, vertragId);
            stmt.setInt(2, extrasId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Löscht alle Extras-Verbindungen für einen Vertrag
    public void deleteByMietvertragId(int vertragId) {
        String sql = "DELETE FROM mietvertrag_extras WHERE id_vertrage = ?";
        try (Connection conn = Supabaseverbindung.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, vertragId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public void updateMietvertragExtras(int vertragId, List<Integer> neueExtrasIds) {
        // Alte Zuordnungen entfernen
        deleteByMietvertragId(vertragId);
        // Neue Zuordnungen anlegen
        for (int extrasId : neueExtrasIds) {
            addMietvertragExtra(vertragId, extrasId);
        }
    }


    // Holt alle Extras-IDs zu einem Vertrag
    public List<Integer> getExtrasIdsByMietvertrag(int vertragId) {
        List<Integer> extrasIds = new ArrayList<>();
        String sql = "SELECT id_extras FROM mietvertrag_extras WHERE id_vertrage = ?";
        try (Connection conn = Supabaseverbindung.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, vertragId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                extrasIds.add(rs.getInt("id_extras"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return extrasIds;
    }

   
    // alle Mietverträge zu einem Extra holen
    public List<Integer> getMietvertragIdsByExtras(int extrasId) {
        List<Integer> vertragIds = new ArrayList<>();
        String sql = "SELECT id_vertrage FROM mietvertrag_extras WHERE id_extras = ?";
        try (Connection conn = Supabaseverbindung.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, extrasId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                vertragIds.add(rs.getInt("id_vertrage"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return vertragIds;
    }
}
