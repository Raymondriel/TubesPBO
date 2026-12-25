package dao;

import exception.KostopiaException;
import model.Pembayaran;
import model.Penyewaan;
import model.TagihanSewa;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DbPenyewaan {

    public void buatPenyewaan(Penyewaan penyewaan) throws KostopiaException {
        Connection conn = null;
        PreparedStatement psSewa = null;
        PreparedStatement psTagihan = null;
        PreparedStatement psKamar = null;
        ResultSet rsKeys = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            String sqlSewa = "INSERT INTO penyewaan (id_user, id_kamar, tanggal_pesan, tanggal_mulai, tanggal_selesai, status_pemesanan) " +
                             "VALUES (?, ?, ?, ?, ?, ?)";
            psSewa = conn.prepareStatement(sqlSewa, Statement.RETURN_GENERATED_KEYS);
            psSewa.setInt(1, penyewaan.getPenyewa().getIdUser());
            psSewa.setInt(2, penyewaan.getKamar().getIdKamar());
            psSewa.setDate(3, penyewaan.getTanggalPesan());
            psSewa.setDate(4, penyewaan.getTanggalMulai());
            psSewa.setDate(5, penyewaan.getTanggalSelesai());
            psSewa.setString(6, penyewaan.getStatusPemesanan());
            psSewa.executeUpdate();

            rsKeys = psSewa.getGeneratedKeys();
            int idPemesanan = 0;
            if (rsKeys.next()) {
                idPemesanan = rsKeys.getInt(1);
                penyewaan.setIdPemesanan(idPemesanan);
            } else {
                throw new KostopiaException("Gagal mendapatkan ID pemesanan baru.");
            }

            TagihanSewa tagihan = penyewaan.getTagihan();
            String sqlTagihan = "INSERT INTO tagihan (id_pemesanan, tanggal_tagihan, jatuh_tempo, total_tagihan, status_tagihan) " +
                                "VALUES (?, ?, ?, ?, ?)";
            psTagihan = conn.prepareStatement(sqlTagihan);
            psTagihan.setInt(1, idPemesanan);
            psTagihan.setDate(2, tagihan.getTanggalTagihan());
            psTagihan.setDate(3, tagihan.getJatuhTempo());
            psTagihan.setDouble(4, tagihan.getTotalTagihan());
            psTagihan.setString(5, tagihan.getStatusTagihan());
            psTagihan.executeUpdate();

            String sqlKamar = "UPDATE kamar SET status_kamar = 'Terisi' WHERE id_kamar = ?";
            psKamar = conn.prepareStatement(sqlKamar);
            psKamar.setInt(1, penyewaan.getKamar().getIdKamar());
            psKamar.executeUpdate();

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    throw new KostopiaException("Gagal rollback transaksi penyewaan: " + ex.getMessage(), ex);
                }
            }
            throw new KostopiaException("Gagal menyimpan transaksi penyewaan: " + e.getMessage(), e);
        } finally {
            closeQuietly(rsKeys);
            closeQuietly(psSewa);
            closeQuietly(psTagihan);
            closeQuietly(psKamar);
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public void prosesPembayaran(TagihanSewa tagihan, Pembayaran pembayaran) throws KostopiaException {
        tagihan.prosesTransaksi(pembayaran.getJumlahBayar());

        Connection conn = null;
        PreparedStatement psBayar = null;
        PreparedStatement psTagihan = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            String sqlBayar = "INSERT INTO pembayaran (id_tagihan, tanggal_bayar, jumlah_bayar, metode_pembayaran, bukti_pembayaran) " +
                              "VALUES (?, ?, ?, ?, ?)";
            psBayar = conn.prepareStatement(sqlBayar);
            psBayar.setInt(1, tagihan.getIdTagihan());
            psBayar.setDate(2, pembayaran.getTanggalBayar());
            psBayar.setDouble(3, pembayaran.getJumlahBayar());
            psBayar.setString(4, pembayaran.getMetodePembayaran());
            psBayar.setString(5, pembayaran.getBuktiPembayaran());
            psBayar.executeUpdate();

            String sqlTagihan = "UPDATE tagihan SET status_tagihan = 'Lunas' WHERE id_tagihan = ?";
            psTagihan = conn.prepareStatement(sqlTagihan);
            psTagihan.setInt(1, tagihan.getIdTagihan());
            psTagihan.executeUpdate();

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    throw new KostopiaException("Gagal rollback transaksi pembayaran: " + ex.getMessage(), ex);
                }
            }
            throw new KostopiaException("Gagal memproses pembayaran: " + e.getMessage(), e);
        } finally {
            closeQuietly(psBayar);
            closeQuietly(psTagihan);
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public List<Object[]> getDaftarPenyewaanDanTagihan() throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT p.id_pemesanan, u.nama AS nama_penyewa, k.nomor_kamar, " +
                     "p.tanggal_mulai, p.tanggal_selesai, p.status_pemesanan, " +
                     "t.id_tagihan, t.total_tagihan, t.status_tagihan, t.tanggal_tagihan, t.jatuh_tempo " +
                     "FROM penyewaan p " +
                     "JOIN user u ON p.id_user = u.id_user " +
                     "JOIN kamar k ON p.id_kamar = k.id_kamar " +
                     "JOIN tagihan t ON p.id_pemesanan = t.id_pemesanan " +
                     "ORDER BY p.id_pemesanan DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new Object[]{
                    rs.getInt("id_pemesanan"),
                    rs.getString("nama_penyewa"),
                    rs.getString("nomor_kamar"),
                    rs.getDate("tanggal_mulai"),
                    rs.getDate("tanggal_selesai"),
                    rs.getString("status_pemesanan"),
                    rs.getInt("id_tagihan"),
                    rs.getDouble("total_tagihan"),
                    rs.getString("status_tagihan"),
                    rs.getDate("tanggal_tagihan"),
                    rs.getDate("jatuh_tempo")
                });
            }
        }
        return rows;
    }

    private void closeQuietly(AutoCloseable resource) {
        if (resource != null) {
            try {
                resource.close();
            } catch (Exception ignored) {
            }
        }
    }
}
