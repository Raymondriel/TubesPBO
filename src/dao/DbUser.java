package dao;

import exception.KostopiaException;
import model.AkunUser;
import model.PemilikKost;
import model.Penyewa;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DbUser {

    public AkunUser login(String email, String password) throws KostopiaException, SQLException {
        String sql = "SELECT * FROM user WHERE email = ? AND password = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String role = rs.getString("role");
                    if ("Pemilik".equalsIgnoreCase(role)) {
                        return new PemilikKost(
                            rs.getInt("id_user"),
                            rs.getString("nama"),
                            rs.getString("email"),
                            rs.getString("password"),
                            rs.getString("no_hp")
                        );
                    } else {
                        return new Penyewa(
                            rs.getInt("id_user"),
                            rs.getString("nama"),
                            rs.getString("email"),
                            rs.getString("password"),
                            rs.getString("no_hp")
                        );
                    }
                }
            }
        }
        throw new KostopiaException("Email atau password salah!");
    }

    public void register(AkunUser user) throws KostopiaException, SQLException {
        String cekSql = "SELECT id_user FROM user WHERE email = ?";
        String insertSql = "INSERT INTO user (nama, email, password, no_hp, role) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement psCek = conn.prepareStatement(cekSql)) {
                psCek.setString(1, user.getEmail());
                try (ResultSet rs = psCek.executeQuery()) {
                    if (rs.next()) {
                        throw new KostopiaException("Email sudah terdaftar. Gunakan email lain.");
                    }
                }
            }
            try (PreparedStatement psInsert = conn.prepareStatement(insertSql)) {
                psInsert.setString(1, user.getNama());
                psInsert.setString(2, user.getEmail());
                psInsert.setString(3, user.getPassword());
                psInsert.setString(4, user.getNoHp());
                psInsert.setString(5, user.getRole());
                psInsert.executeUpdate();
            }
        }
    }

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
