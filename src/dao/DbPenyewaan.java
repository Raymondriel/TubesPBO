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
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class DbPenyewaan {

    public void buatPenyewaan(Penyewaan penyewaan) throws KostopiaException {
        if (penyewaan.getTagihan().isEmpty()) {
            throw new KostopiaException("Penyewaan harus memiliki minimal satu tagihan.");
        }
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

            String sqlTagihan = "INSERT INTO tagihan (id_pemesanan, tanggal_tagihan, jatuh_tempo, total_tagihan, status_tagihan) " +
                                "VALUES (?, ?, ?, ?, ?)";
            psTagihan = conn.prepareStatement(sqlTagihan);
            for (TagihanSewa tagihan : penyewaan.getTagihan()) {
                psTagihan.setInt(1, idPemesanan);
                psTagihan.setDate(2, tagihan.getTanggalTagihan());
                psTagihan.setDate(3, tagihan.getJatuhTempo());
                psTagihan.setDouble(4, tagihan.getTotalTagihan());
                psTagihan.setString(5, tagihan.getStatusTagihan());
                psTagihan.addBatch();
            }
            psTagihan.executeBatch();

            String sqlKamar = "UPDATE kamar SET status_kamar = 'Terisi' WHERE id_kamar = ?";
            psKamar = conn.prepareStatement(sqlKamar);
            psKamar.setInt(1, penyewaan.getKamar().getIdKamar());
            psKamar.executeUpdate();

            conn.commit();
        } catch (SQLException | KostopiaException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    e.addSuppressed(ex);
                }
            }
            if (e instanceof KostopiaException) {
                throw (KostopiaException) e;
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

    public void prosesPembayaran(int idTagihan, Pembayaran pembayaran) throws KostopiaException {
        if (idTagihan <= 0 || pembayaran == null || pembayaran.getIdTagihan() != idTagihan) {
            throw new KostopiaException("Tagihan dan pembayaran harus tersedia.");
        }
        double nominal = pembayaran.getJumlahBayar();
        if (!Double.isFinite(nominal) || nominal <= 0) {
            throw new KostopiaException("Nominal pembayaran harus lebih dari 0.");
        }
        BigDecimal nominalDecimal = BigDecimal.valueOf(nominal);

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                BigDecimal totalTagihan;
                String statusTagihan;
                String statusPemesanan;
                String sqlTagihan = "SELECT t.total_tagihan, t.status_tagihan, p.status_pemesanan "
                    + "FROM tagihan t JOIN penyewaan p ON p.id_pemesanan = t.id_pemesanan "
                    + "WHERE t.id_tagihan = ? FOR UPDATE";
                try (PreparedStatement ps = conn.prepareStatement(sqlTagihan)) {
                    ps.setInt(1, idTagihan);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new KostopiaException("Tagihan tidak ditemukan.");
                        }
                        totalTagihan = rs.getBigDecimal("total_tagihan");
                        statusTagihan = rs.getString("status_tagihan");
                        statusPemesanan = rs.getString("status_pemesanan");
                    }
                }
                if ("Lunas".equalsIgnoreCase(statusTagihan)) {
                    throw new KostopiaException("Tagihan ini sudah lunas.");
                }
                if ("Batal".equalsIgnoreCase(statusPemesanan)) {
                    throw new KostopiaException("Pembayaran tidak dapat dilakukan untuk penyewaan yang dibatalkan.");
                }

                BigDecimal totalDibayar;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT COALESCE(SUM(jumlah_bayar), 0) FROM pembayaran WHERE id_tagihan = ?")) {
                    ps.setInt(1, idTagihan);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        totalDibayar = rs.getBigDecimal(1);
                    }
                }
                BigDecimal sisaTagihan = totalTagihan.subtract(totalDibayar);
                if (nominalDecimal.compareTo(sisaTagihan) > 0) {
                    throw new KostopiaException(String.format(
                        "Pembayaran melebihi sisa tagihan (Rp %,.0f).", sisaTagihan.doubleValue()));
                }

                String sqlBayar = "INSERT INTO pembayaran (id_tagihan, tanggal_bayar, jumlah_bayar, metode_pembayaran, bukti_pembayaran) "
                    + "VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlBayar)) {
                    ps.setInt(1, idTagihan);
                    ps.setDate(2, pembayaran.getTanggalBayar());
                    ps.setDouble(3, nominal);
                    ps.setString(4, pembayaran.getMetodePembayaran());
                    ps.setString(5, pembayaran.getBuktiPembayaran());
                    ps.executeUpdate();
                }

                if (nominalDecimal.compareTo(sisaTagihan) == 0) {
                    Db.jalankan(conn, "UPDATE tagihan SET status_tagihan = 'Lunas' WHERE id_tagihan = ?",
                        idTagihan);
                }
                conn.commit();
            } catch (SQLException | KostopiaException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                if (e instanceof KostopiaException) {
                    throw (KostopiaException) e;
                }
                throw new KostopiaException("Gagal memproses pembayaran: " + e.getMessage(), e);
            }
        } catch (SQLException e) {
            throw new KostopiaException("Gagal memproses pembayaran: " + e.getMessage(), e);
        }
    }

    public List<Object[]> getDaftarPenyewaanDanTagihan() throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT p.id_pemesanan, u.nama AS nama_penyewa, k.nomor_kamar, " +
                     "p.tanggal_mulai, p.tanggal_selesai, p.status_pemesanan, " +
                     "t.id_tagihan, t.total_tagihan, t.status_tagihan, t.tanggal_tagihan, t.jatuh_tempo, " +
                     "COALESCE(b.total_dibayar, 0) AS total_dibayar, " +
                     "(t.total_tagihan - COALESCE(b.total_dibayar, 0)) AS sisa_tagihan " +
                     "FROM penyewaan p " +
                     "JOIN user u ON p.id_user = u.id_user " +
                     "JOIN kamar k ON p.id_kamar = k.id_kamar " +
                     "LEFT JOIN tagihan t ON p.id_pemesanan = t.id_pemesanan " +
                     "LEFT JOIN (SELECT id_tagihan, SUM(jumlah_bayar) AS total_dibayar " +
                     "FROM pembayaran GROUP BY id_tagihan) b ON b.id_tagihan = t.id_tagihan " +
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
                    rs.getObject("id_tagihan"),
                    rs.getObject("total_tagihan"),
                    rs.getString("status_tagihan"),
                    rs.getDate("tanggal_tagihan"),
                    rs.getDate("jatuh_tempo"),
                    rs.getDouble("total_dibayar"),
                    rs.getObject("sisa_tagihan")
                });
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
                Db.jalankan(conn, "UPDATE kamar SET status_kamar = 'Tersedia' WHERE id_kamar = "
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
                + "SELECT id_pemesanan, ?, ?, ? FROM penyewaan "
                + "WHERE id_pemesanan = ? AND status_pemesanan <> 'Batal'",
                java.sql.Date.valueOf(java.time.LocalDate.now()),
                java.sql.Date.valueOf(java.time.LocalDate.now().plusDays(5)), total, idPemesanan) != 1) {
            throw new KostopiaException("Penyewaan tidak ditemukan atau sudah dibatalkan.");
        }
    }

    public void ubahTagihan(int idTagihan, double total) throws SQLException, KostopiaException {
        cekNominal(total);
        if (Db.jalankan("UPDATE tagihan SET total_tagihan = ? WHERE id_tagihan = ? AND status_tagihan = 'Belum Lunas' "
                + "AND NOT EXISTS (SELECT 1 FROM pembayaran WHERE pembayaran.id_tagihan = tagihan.id_tagihan)",
                total, idTagihan) != 1) {
            throw new KostopiaException("Hanya tagihan Belum Lunas tanpa pembayaran yang bisa diubah.");
        }
    }

    public void hapusTagihan(int idTagihan) throws SQLException, KostopiaException {
        if (Db.jalankan("DELETE FROM tagihan WHERE id_tagihan = ? AND status_tagihan = 'Belum Lunas' "
                + "AND NOT EXISTS (SELECT 1 FROM pembayaran WHERE pembayaran.id_tagihan = tagihan.id_tagihan)",
                idTagihan) != 1) {
            throw new KostopiaException("Tagihan hanya dapat dihapus jika Belum Lunas dan belum memiliki pembayaran.");
        }
    }

    private void cekNominal(double total) throws KostopiaException {
        if (!Double.isFinite(total) || total <= 0) {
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
