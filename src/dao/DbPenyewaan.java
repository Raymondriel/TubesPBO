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
            try (PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM tagihan t "
                    + "JOIN penyewaan p ON p.id_pemesanan = t.id_pemesanan WHERE p.id_user = ? "
                    + "AND p.status_pemesanan <> 'Batal' AND t.status_tagihan = 'Belum Lunas' LIMIT 1")) {
                ps.setInt(1, penyewaan.getPenyewa().getIdUser());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        conn.rollback();
                        throw new KostopiaException("Masih ada tagihan Belum Lunas. "
                                + "Tunggu pemilik mengonfirmasi pembayaran sebelum menyewa lagi.");
                    }
                }
            }
            // Kamar dikunci lebih dulu; gagal jika sudah disewa orang lain sejak layar dibuka.
            String sqlKamar = "UPDATE kamar SET status_kamar = 'Terisi', fasilitas = ? "
                    + "WHERE id_kamar = ? AND status_kamar = 'Tersedia'";
            psKamar = conn.prepareStatement(sqlKamar);
            psKamar.setString(1, penyewaan.getKamar().getFasilitas());
            psKamar.setInt(2, penyewaan.getKamar().getIdKamar());
            if (psKamar.executeUpdate() != 1) {
                conn.rollback();
                throw new KostopiaException("Kamar " + penyewaan.getKamar().getNomorKamar()
                        + " sudah tidak tersedia. Pilih kamar lain.");
            }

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

    /** Sewa yang tanggal selesainya sudah lewat ditutup dan kamarnya dikembalikan. */
    public void tutupSewaLewat() throws SQLException {
        java.sql.Date hariIni = java.sql.Date.valueOf(java.time.LocalDate.now());
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Db.jalankan(conn, "UPDATE kamar SET status_kamar = 'Tersedia', fasilitas = '' "
                        + "WHERE status_kamar = 'Terisi' AND id_kamar IN (SELECT id_kamar FROM penyewaan "
                        + "WHERE status_pemesanan = 'Aktif' AND tanggal_selesai < ?)", hariIni);
                Db.jalankan(conn, "UPDATE penyewaan SET status_pemesanan = 'Selesai' "
                        + "WHERE status_pemesanan = 'Aktif' AND tanggal_selesai < ?", hariIni);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void prosesPembayaran(TagihanSewa tagihan, Pembayaran pembayaran) throws KostopiaException {
        tagihan.prosesTransaksi(pembayaran.getJumlahBayar());
        if (pembayaran.getBuktiPembayaran() == null || pembayaran.getBuktiPembayaran().trim().isEmpty()) {
            throw new KostopiaException("Upload bukti pembayaran terlebih dahulu.");
        }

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

            // Kirim ulang sebelum dikonfirmasi = koreksi, bukan pembayaran baru.
            int lama = Db.jalankan(conn, "UPDATE pembayaran SET tanggal_bayar = ?, jumlah_bayar = ?, "
                    + "metode_pembayaran = ?, bukti_pembayaran = ? WHERE id_tagihan = ?",
                    pembayaran.getTanggalBayar(), pembayaran.getJumlahBayar(), pembayaran.getMetodePembayaran(),
                    pembayaran.getBuktiPembayaran(), tagihan.getIdTagihan());
            if (lama == 0) {
                String sqlBayar = "INSERT INTO pembayaran (id_tagihan, tanggal_bayar, jumlah_bayar, metode_pembayaran, bukti_pembayaran) "
                        + "VALUES (?, ?, ?, ?, ?)";
                psBayar = conn.prepareStatement(sqlBayar);
                psBayar.setInt(1, tagihan.getIdTagihan());
                psBayar.setDate(2, pembayaran.getTanggalBayar());
                psBayar.setDouble(3, pembayaran.getJumlahBayar());
                psBayar.setString(4, pembayaran.getMetodePembayaran());
                psBayar.setString(5, pembayaran.getBuktiPembayaran());
                psBayar.executeUpdate();
            }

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
                     "SELECT pb.bukti_pembayaran, pb.jumlah_bayar, t.total_tagihan FROM pembayaran pb "
                     + "JOIN tagihan t ON t.id_tagihan = pb.id_tagihan "
                     + "WHERE pb.id_tagihan = ? ORDER BY pb.id_pembayaran DESC LIMIT 1")) {
                ps.setInt(1, idTagihan);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next() || rs.getString(1) == null || rs.getString(1).trim().isEmpty()) {
                        throw new KostopiaException("Tagihan belum memiliki bukti pembayaran.");
                    }
                    if (rs.getDouble(2) != rs.getDouble(3)) {
                        throw new KostopiaException("Nominal pembayaran tidak sama dengan total tagihan.");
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

    /**
     * Tagihan ikut disesuaikan dengan harga per bulan saat menyewa. Tambahan bulan masuk ke tagihan
     * yang belum dibayar (atau tagihan baru); tagihan yang sudah ada pembayarannya tidak diubah.
     */
    public void ubahTanggalSelesai(int idPemesanan, java.sql.Date selesai) throws SQLException, KostopiaException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                sesuaikanTagihan(conn, idPemesanan, selesai);
                Db.jalankan(conn, "UPDATE penyewaan SET tanggal_selesai = ? WHERE id_pemesanan = ?",
                        selesai, idPemesanan);
                conn.commit();
            } catch (SQLException | KostopiaException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private void sesuaikanTagihan(Connection conn, int idPemesanan, java.sql.Date selesai)
            throws SQLException, KostopiaException {
        java.sql.Date mulai;
        java.sql.Date selesaiLama;
        try (PreparedStatement ps = conn.prepareStatement("SELECT tanggal_mulai, tanggal_selesai FROM penyewaan "
                + "WHERE id_pemesanan = ? AND status_pemesanan = 'Aktif'")) {
            ps.setInt(1, idPemesanan);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new KostopiaException("Hanya sewa Aktif yang bisa diubah.");
                }
                mulai = rs.getDate(1);
                selesaiLama = rs.getDate(2);
            }
        }
        long bulanBaru = Penyewaan.hitungDurasiBulan(mulai.toLocalDate(), selesai.toLocalDate());
        long bulanLama = Penyewaan.hitungDurasiBulan(mulai.toLocalDate(), selesaiLama.toLocalDate());
        if (bulanBaru == bulanLama) {
            return;
        }

        double total = 0;
        List<int[]> belumDibayar = new ArrayList<>();
        List<Double> nominal = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("SELECT t.id_tagihan, t.total_tagihan, t.status_tagihan, "
                + "(SELECT COUNT(*) FROM pembayaran pb WHERE pb.id_tagihan = t.id_tagihan) AS dibayar "
                + "FROM tagihan t WHERE t.id_pemesanan = ? ORDER BY t.id_tagihan DESC")) {
            ps.setInt(1, idPemesanan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    total += rs.getDouble(2);
                    if ("Belum Lunas".equals(rs.getString(3)) && rs.getInt(4) == 0) {
                        belumDibayar.add(new int[]{rs.getInt(1)});
                        nominal.add(rs.getDouble(2));
                    }
                }
            }
        }
        double selisih = Math.round(total / bulanLama * bulanBaru - total);

        if (selisih > 0) {
            if (!belumDibayar.isEmpty()) {
                Db.jalankan(conn, "UPDATE tagihan SET total_tagihan = total_tagihan + ? WHERE id_tagihan = ?",
                        selisih, belumDibayar.get(0)[0]);
            } else {
                java.time.LocalDate hariIni = java.time.LocalDate.now();
                Db.jalankan(conn, "INSERT INTO tagihan (id_pemesanan, tanggal_tagihan, jatuh_tempo, total_tagihan, "
                        + "status_tagihan) VALUES (?, ?, ?, ?, 'Belum Lunas')", idPemesanan,
                        java.sql.Date.valueOf(hariIni), java.sql.Date.valueOf(hariIni.plusDays(5)), selisih);
            }
            return;
        }
        double kurang = -selisih;
        for (int i = 0; i < belumDibayar.size() && kurang > 0; i++) {
            double potong = Math.min(kurang, nominal.get(i));
            if (potong == nominal.get(i)) {
                Db.jalankan(conn, "DELETE FROM tagihan WHERE id_tagihan = ?", belumDibayar.get(i)[0]);
            } else {
                Db.jalankan(conn, "UPDATE tagihan SET total_tagihan = total_tagihan - ? WHERE id_tagihan = ?",
                        potong, belumDibayar.get(i)[0]);
            }
            kurang -= potong;
        }
        if (kurang > 0) {
            throw new KostopiaException("Masa sewa tidak bisa diperpendek karena bulan tersebut sudah dibayar.");
        }
    }

    public void hapusSewa(int idPemesanan) throws SQLException, KostopiaException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT 1 FROM tagihan WHERE id_pemesanan = ? AND status_tagihan = 'Lunas' LIMIT 1")) {
            ps.setInt(1, idPemesanan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    throw new KostopiaException("Sewa ini punya tagihan Lunas yang tercatat di laporan, "
                            + "jadi tidak bisa dihapus.");
                }
            }
        }
        if (Db.jalankan("DELETE FROM penyewaan WHERE id_pemesanan = ? AND status_pemesanan <> 'Aktif'", idPemesanan) != 1) {
            throw new KostopiaException("Sewa Aktif tidak bisa dihapus. Batalkan atau selesaikan dulu.");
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
