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

            String sqlKamar = "UPDATE kamar SET status_kamar = 'Terisi', fasilitas = ? WHERE id_kamar = ?";
            psKamar = conn.prepareStatement(sqlKamar);
            psKamar.setString(1, penyewaan.getKamar().getFasilitas());
            psKamar.setInt(2, penyewaan.getKamar().getIdKamar());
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

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            String sqlTagihan = "SELECT id_tagihan FROM tagihan "
                    + "WHERE id_tagihan = ? AND status_tagihan = 'Belum Lunas' AND total_tagihan = ? "
                    + "AND id_pemesanan IN "
                    + "(SELECT id_pemesanan FROM penyewaan WHERE status_pemesanan <> 'Batal')";
            try (PreparedStatement psTagihan = conn.prepareStatement(sqlTagihan)) {
                psTagihan.setInt(1, tagihan.getIdTagihan());
                psTagihan.setDouble(2, tagihan.getTotalTagihan());
                try (ResultSet rs = psTagihan.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        throw new KostopiaException("Tagihan sudah lunas, berubah, atau sewanya dibatalkan.");
                    }
                }
            }

            String sqlBayar = "INSERT INTO pembayaran (id_tagihan, tanggal_bayar, jumlah_bayar, metode_pembayaran, bukti_pembayaran) " +
                              "VALUES (?, ?, ?, ?, ?)";
            psBayar = conn.prepareStatement(sqlBayar);
            psBayar.setInt(1, tagihan.getIdTagihan());
            psBayar.setDate(2, pembayaran.getTanggalBayar());
            psBayar.setDouble(3, pembayaran.getJumlahBayar());
            psBayar.setString(4, pembayaran.getMetodePembayaran());
            psBayar.setString(5, pembayaran.getBuktiPembayaran());
            psBayar.executeUpdate();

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
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public void ubahStatusTagihan(int idTagihan, String status) throws SQLException, KostopiaException {
        if (!"Lunas".equals(status) && !"Belum Lunas".equals(status)) {
            throw new KostopiaException("Status tagihan tidak valid.");
        }
        if ("Lunas".equals(status)) {
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                     "SELECT 1 FROM pembayaran WHERE id_tagihan = ? LIMIT 1")) {
                ps.setInt(1, idTagihan);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new KostopiaException("Tagihan belum memiliki bukti pembayaran.");
                    }
                }
            }
        }

        if (Db.jalankan("UPDATE tagihan SET status_tagihan = ? "
                + "WHERE id_tagihan = ? AND status_tagihan <> ?",
                status, idTagihan, status) != 1) {
            throw new KostopiaException(status.equals("Lunas")
                ? "Tagihan sudah lunas atau tidak ditemukan."
                : "Tagihan sudah berstatus Belum Lunas atau tidak ditemukan.");
        }
    }

    public void perbaruiBuktiPembayaran(int idTagihan, String bukti) throws SQLException, KostopiaException {
        String sql = "UPDATE pembayaran SET bukti_pembayaran = ? WHERE id_tagihan = ? " +
                     "ORDER BY id_pembayaran DESC LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bukti);
            ps.setInt(2, idTagihan);
            if (ps.executeUpdate() != 1) {
                throw new KostopiaException("Tidak ditemukan pembayaran untuk tagihan ini.");
            }
        }
    }

    public List<Object[]> getDaftarPenyewaanDanTagihan() throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT p.id_pemesanan, u.nama AS nama_penyewa, k.nomor_kamar, " +
                     "p.tanggal_mulai, p.tanggal_selesai, p.status_pemesanan, " +
                     "t.id_tagihan, t.total_tagihan, t.status_tagihan, t.tanggal_tagihan, t.jatuh_tempo, " +
                     "k.fasilitas AS fasilitas_tambahan, pb.bukti_pembayaran " +
                     "FROM penyewaan p " +
                     "JOIN user u ON p.id_user = u.id_user " +
                     "JOIN kamar k ON p.id_kamar = k.id_kamar " +
                     "LEFT JOIN tagihan t ON p.id_pemesanan = t.id_pemesanan " +
                     "LEFT JOIN pembayaran pb ON pb.id_tagihan = t.id_tagihan " +
                     "AND pb.id_pembayaran = (SELECT MAX(pb2.id_pembayaran) FROM pembayaran pb2 " +
                     "WHERE pb2.id_tagihan = t.id_tagihan) " +
                     "ORDER BY p.id_pemesanan DESC";
        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                        rs.getInt("id_pemesanan"),
                        rs.getString("nama_penyewa"),
                        rs.getString("nomor_kamar"),
                        rs.getDate("tanggal_mulai"),
                        rs.getDate("tanggal_selesai"),
                        rs.getString("status_pemesanan"),
                        rs.getObject("id_tagihan"),
                        rs.getObject("total_tagihan"),
                        rs.getString("status_tagihan"),
                        rs.getDate("tanggal_tagihan"),
                        rs.getDate("jatuh_tempo"),
                        rs.getString("fasilitas_tambahan"),
                        rs.getString("bukti_pembayaran")
                    });
                }
            }
        }
        return rows;
    }

    /** Hanya transaksi milik satu penyewa. */
    public List<Object[]> getDaftarPenyewaanDanTagihan(int idUser) throws SQLException {
        List<Object[]> hasil = new ArrayList<>();
        String sql = "SELECT id_pemesanan FROM penyewaan WHERE id_user = ?";
        List<Integer> milik = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    milik.add(rs.getInt(1));
                }
            }
        }
        for (Object[] baris : getDaftarPenyewaanDanTagihan()) {
            if (milik.contains((Integer) baris[0])) {
                hasil.add(baris);
            }
        }
        return hasil;
    }


    /** Status akhir 'Selesai' atau 'Batal'; kamar kembali Tersedia. */
    public void akhiriSewa(int idPemesanan, String status) throws SQLException, KostopiaException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (Db.jalankan(conn, "UPDATE penyewaan SET status_pemesanan = ? "
                        + "WHERE id_pemesanan = ? AND status_pemesanan = 'Aktif'", status, idPemesanan) != 1) {
                    conn.rollback();
                    throw new KostopiaException("Hanya sewa berstatus Aktif yang bisa diakhiri.");
                }
                Db.jalankan(conn, "UPDATE kamar SET status_kamar = 'Tersedia', fasilitas = '' WHERE id_kamar = "
                    + "(SELECT id_kamar FROM penyewaan WHERE id_pemesanan = ?)", idPemesanan);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void ubahTanggalSelesai(int idPemesanan, java.sql.Date selesai) throws SQLException, KostopiaException {
        java.sql.Date mulai;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT tanggal_mulai FROM penyewaan "
                 + "WHERE id_pemesanan = ? AND status_pemesanan = 'Aktif'")) {
            ps.setInt(1, idPemesanan);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new KostopiaException("Hanya sewa Aktif yang bisa diubah.");
                }
                mulai = rs.getDate(1);
            }
        }
        Penyewaan.hitungDurasiBulan(mulai.toLocalDate(), selesai.toLocalDate());
        Db.jalankan("UPDATE penyewaan SET tanggal_selesai = ? WHERE id_pemesanan = ?", selesai, idPemesanan);
    }

    public void hapusSewa(int idPemesanan) throws SQLException, KostopiaException {
        if (Db.jalankan("DELETE FROM penyewaan WHERE id_pemesanan = ? AND status_pemesanan <> 'Aktif'", idPemesanan) != 1) {
            throw new KostopiaException("Sewa Aktif tidak bisa dihapus. Batalkan atau selesaikan dulu.");
        }
    }

    public void buatTagihan(int idPemesanan, double total) throws SQLException, KostopiaException {
        cekNominal(total);
        if (Db.jalankan("INSERT INTO tagihan (id_pemesanan, tanggal_tagihan, jatuh_tempo, total_tagihan) "
                + "SELECT ?, ?, ?, ? FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM tagihan WHERE id_pemesanan = ?)",
                idPemesanan, java.sql.Date.valueOf(java.time.LocalDate.now()),
                java.sql.Date.valueOf(java.time.LocalDate.now().plusDays(5)), total, idPemesanan) != 1) {
            throw new KostopiaException("Sewa ini sudah punya tagihan.");
        }
    }

    public void ubahTagihan(int idTagihan, double total) throws SQLException, KostopiaException {
        cekNominal(total);
        if (Db.jalankan("UPDATE tagihan SET total_tagihan = ? WHERE id_tagihan = ? AND status_tagihan = 'Belum Lunas'",
                total, idTagihan) != 1) {
            throw new KostopiaException("Hanya tagihan Belum Lunas yang bisa diubah.");
        }
    }

    public void hapusTagihan(int idTagihan) throws SQLException, KostopiaException {
        if (Db.jalankan("DELETE FROM tagihan WHERE id_tagihan = ? AND status_tagihan = 'Belum Lunas'", idTagihan) != 1) {
            throw new KostopiaException("Hanya tagihan Belum Lunas yang bisa dihapus.");
        }
    }

    private void cekNominal(double total) throws KostopiaException {
        if (total <= 0) {
            throw new KostopiaException("Total tagihan harus lebih dari 0.");
        }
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
