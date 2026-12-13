package dao;

import model.PemilikKost;
import model.Penyewa;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DbUser {

    public List<PemilikKost> getAllPemilik() throws SQLException {
        List<PemilikKost> list = new ArrayList<>();
        String sql = "SELECT * FROM user WHERE role = 'Pemilik' ORDER BY nama";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new PemilikKost(
                    rs.getInt("id_user"),
                    rs.getString("nama"),
                    rs.getString("email"),
                    rs.getString("password"),
                    rs.getString("no_hp")
                ));
            }
        }
        return list;
    }

    public List<Penyewa> getAllPenyewa() throws SQLException {
        List<Penyewa> list = new ArrayList<>();
        String sql = "SELECT * FROM user WHERE role = 'Penyewa' ORDER BY nama";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Penyewa(
                    rs.getInt("id_user"),
                    rs.getString("nama"),
                    rs.getString("email"),
                    rs.getString("password"),
                    rs.getString("no_hp")
                ));
            }
        }
        return list;
    }
}
