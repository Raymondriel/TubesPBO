package dao;

import model.Komplain;
import model.Penyewa;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DbKomplain {

    public List<Komplain> getAllKomplain() throws SQLException {
        List<Komplain> list = new ArrayList<>();
        String sql = "SELECT c.*, u.nama, u.email, u.no_hp " +
                     "FROM komplain c " +
                     "JOIN user u ON c.id_user = u.id_user " +
                     "ORDER BY c.id_komplain DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Penyewa penyewa = new Penyewa(
                    rs.getInt("id_user"),
                    rs.getString("nama"),
                    rs.getString("email"),
                    "",
                    rs.getString("no_hp")
                );
                list.add(new Komplain(
                    rs.getInt("id_komplain"),
                    penyewa,
                    rs.getString("judul"),
                    rs.getString("deskripsi"),
                    rs.getDate("tanggal_komplain"),
                    rs.getString("status_komplain"),
                    rs.getString("tanggapan")
                ));
            }
        }
        return list;
    }

    public void ajukanKomplain(Komplain komplain) throws SQLException {
        String sql = "INSERT INTO komplain (id_user, judul, deskripsi, tanggal_komplain, status_komplain, tanggapan) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, komplain.getPenyewa().getIdUser());
            ps.setString(2, komplain.getJudul());
            ps.setString(3, komplain.getDeskripsi());
            ps.setDate(4, komplain.getTanggalKomplain());
            ps.setString(5, komplain.getStatusKomplain());
            ps.setString(6, komplain.getTanggapan());
            ps.executeUpdate();
        }
    }

    /** Penyewa hanya bisa mengubah komplain yang belum diproses. */
    public boolean ubahKomplain(int id, String judul, String deskripsi) throws SQLException {
        return Db.jalankan("UPDATE komplain SET judul = ?, deskripsi = ? WHERE id_komplain = ? "
            + "AND status_komplain = 'Diajukan'", judul, deskripsi, id) == 1;
    }

    /** Hanya komplain yang belum diproses atau dijawab yang bisa dihapus. */
    public boolean hapusKomplain(int id) throws SQLException {
        return Db.jalankan("DELETE FROM komplain WHERE id_komplain = ? AND status_komplain = 'Diajukan' "
            + "AND (tanggapan IS NULL OR TRIM(tanggapan) = '')", id) == 1;
    }

    public void tanggapiKomplain(int idKomplain, String statusKomplain, String tanggapan) throws SQLException {
        String sql = "UPDATE komplain SET status_komplain = ?, tanggapan = ? WHERE id_komplain = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statusKomplain);
            ps.setString(2, tanggapan);
            ps.setInt(3, idKomplain);
            ps.executeUpdate();
        }
    }
}
