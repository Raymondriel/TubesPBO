package dao;

import exception.KostopiaException;
import model.AkunUser;
import model.PemilikKost;
import model.Penyewa;
import util.PasswordUtil;
import contracts.ICrud;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DbUser implements ICrud<AkunUser> {

    @Override
    public List<AkunUser> getAll() throws SQLException {
        List<AkunUser> list = new ArrayList<>();
        list.addAll(getAllPemilik());
        list.addAll(getAllPenyewa());
        return list;
    }

    @Override
    public void tambah(AkunUser user) throws KostopiaException, SQLException {
        register(user);
    }

    private static void periksa(AkunUser u, boolean passwordWajib) throws KostopiaException {
        if (!u.getEmail().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new KostopiaException("Format email tidak valid, contoh: nama@gmail.com");
        }
        if (!u.getNoHp().matches("\\+?\\d{9,15}")) {
            throw new KostopiaException("Nomor HP harus 9 sampai 15 angka.");
        }
        if ((passwordWajib || !u.getPassword().isEmpty()) && u.getPassword().length() < 6) {
            throw new KostopiaException("Password minimal 6 karakter.");
        }
    }

    /** Password kosong berarti tidak diganti. Role tidak diubah. */
    @Override
    public void ubah(AkunUser u) throws KostopiaException, SQLException {
        periksa(u, false);
        try {
            Db.jalankan("UPDATE user SET nama = ?, email = ?, no_hp = ? WHERE id_user = ?",
                u.getNama(), u.getEmail(), u.getNoHp(), u.getIdUser());
        } catch (SQLException e) {
            throw new KostopiaException("Gagal mengubah. Email mungkin sudah dipakai.", e);
        }
        if (!u.getPassword().isEmpty()) {
            Db.jalankan("UPDATE user SET password = ? WHERE id_user = ?",
                PasswordUtil.hash(u.getPassword()), u.getIdUser());
        }
    }

    @Override
    public void hapus(int id) throws KostopiaException {
        try {
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM kamar WHERE id_user = ? LIMIT 1")) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        throw new KostopiaException("Pemilik ini masih punya kamar, jadi tidak bisa dihapus.");
                    }
                }
            }
            if (Db.jalankan("DELETE FROM user WHERE id_user = ?", id) == 0) {
                throw new KostopiaException("Akun yang sedang dipakai tidak bisa dihapus.");
            }
        } catch (SQLException e) {
            throw new KostopiaException("User tidak bisa dihapus karena punya kamar, sewa, atau pengeluaran.", e);
        }
    }


    public AkunUser login(String email, String password) throws KostopiaException, SQLException {
        String sql = "SELECT * FROM user WHERE email = ? AND password = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, PasswordUtil.hash(password));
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
        periksa(user, true);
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
                psInsert.setString(3, PasswordUtil.hash(user.getPassword()));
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
