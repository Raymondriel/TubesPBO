package dao;

import exception.KostopiaException;
import model.KamarBase;
import model.KamarReguler;
import model.KamarVIP;
import model.KategoriKamar;
import model.FasilitasTambahan;
import model.PemilikKost;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;


public class DbKamar {

    private KamarBase mapRowToKamar(ResultSet rs) throws SQLException {
        PemilikKost pemilik = new PemilikKost(
            rs.getInt("id_user"),
            rs.getString("nama_pemilik"),
            rs.getString("email_pemilik"),
            "",
            rs.getString("no_hp_pemilik")
        );
        KategoriKamar kategori = new KategoriKamar(
            rs.getInt("id_kategori"),
            rs.getString("nama_kategori"),
            rs.getString("deskripsi_kategori")
        );

        int idKamar = rs.getInt("id_kamar");
        String nomor = rs.getString("nomor_kamar");
        String status = rs.getString("status_kamar");
        boolean vip = "VIP".equalsIgnoreCase(kategori.getNamaKategori());
        Set<FasilitasTambahan> fasilitasTerpilih =
            FasilitasTambahan.dariDaftar(rs.getString("fasilitas"));
        if (vip) {
            fasilitasTerpilih.removeIf(FasilitasTambahan::isTermasukVip);
        }
        String fasilitas = FasilitasTambahan.keDaftar(fasilitasTerpilih);

        if (vip) {
            return new KamarVIP(idKamar, pemilik, kategori, nomor, status, fasilitas);
        } else {
            return new KamarReguler(idKamar, pemilik, kategori, nomor, status, fasilitas);
        }
    }

    private String baseSelectQuery() {
        return "SELECT k.*, u.nama AS nama_pemilik, u.email AS email_pemilik, u.no_hp AS no_hp_pemilik, " +
               "kat.nama_kategori, kat.deskripsi AS deskripsi_kategori " +
               "FROM kamar k " +
               "JOIN user u ON k.id_user = u.id_user " +
               "JOIN kategori_kamar kat ON k.id_kategori = kat.id_kategori ";
    }

    public List<KamarBase> getAllKamar() throws SQLException {
        List<KamarBase> list = new ArrayList<>();
        String sql = baseSelectQuery() + "ORDER BY k.nomor_kamar ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToKamar(rs));
            }
        }
        return list;
    }

    public List<KamarBase> getKamarTersedia() throws SQLException {
        List<KamarBase> list = new ArrayList<>();
        String sql = baseSelectQuery() + "WHERE k.status_kamar = 'Tersedia' ORDER BY k.nomor_kamar ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToKamar(rs));
            }
        }
        return list;
    }

    public List<KategoriKamar> getAllKategori() throws SQLException {
        List<KategoriKamar> list = new ArrayList<>();
        String sql = "SELECT * FROM kategori_kamar ORDER BY id_kategori ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new KategoriKamar(
                    rs.getInt("id_kategori"),
                    rs.getString("nama_kategori"),
                    rs.getString("deskripsi")
                ));
            }
        }
        return list;
    }

    public void tambahKamar(KamarBase kamar) throws SQLException, KostopiaException {
        validasi(kamar);
        if ("Terisi".equals(kamar.getStatusKamar())) {
            throw new KostopiaException("Status Terisi hanya diisi otomatis saat kamar disewa.");
        }
        String sql = "INSERT INTO kamar (id_user, id_kategori, nomor_kamar, status_kamar, harga, fasilitas) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kamar.getPemilik().getIdUser());
            ps.setInt(2, kamar.getKategori().getIdKategori());
            ps.setString(3, kamar.getNomorKamar());
            ps.setString(4, kamar.getStatusKamar());
            ps.setDouble(5, kamar.getHarga());
            ps.setString(6, kamar.getFasilitas());
            ps.executeUpdate();
        }
    }

    public void ubahKamar(KamarBase kamar) throws SQLException, KostopiaException {
        validasi(kamar);
        boolean disewa = punyaSewaAktif(kamar.getIdKamar());
        if (disewa != "Terisi".equals(kamar.getStatusKamar())) {
            throw new KostopiaException(disewa
                ? "Kamar sedang disewa. Selesaikan atau batalkan sewanya dulu."
                : "Status Terisi hanya diisi otomatis saat kamar disewa.");
        }
        String sql = "UPDATE kamar SET id_user = ?, id_kategori = ?, nomor_kamar = ?, " +
                     "status_kamar = ?, harga = ? WHERE id_kamar = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kamar.getPemilik().getIdUser());
            ps.setInt(2, kamar.getKategori().getIdKategori());
            ps.setString(3, kamar.getNomorKamar());
            ps.setString(4, kamar.getStatusKamar());
            ps.setDouble(5, kamar.getHarga());
            ps.setInt(6, kamar.getIdKamar());
            ps.executeUpdate();
        }
    }

    public void hapusKamar(int idKamar) throws SQLException, KostopiaException {
        String sql = "DELETE FROM kamar WHERE id_kamar = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idKamar);
            ps.executeUpdate();
        } catch (java.sql.SQLIntegrityConstraintViolationException e) {
            throw new KostopiaException("Kamar punya riwayat sewa sehingga tidak bisa dihapus.", e);
        }
    }

    private void validasi(KamarBase kamar) throws KostopiaException {
        if (kamar.getHarga() <= 0) {
            throw new KostopiaException("Harga harus lebih dari 0.");
        }
        if (kamar.getPemilik() == null || kamar.getKategori() == null) {
            throw new KostopiaException("Pemilik dan kategori wajib dipilih.");
        }
    }

    public boolean punyaSewaAktif(int idKamar) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT 1 FROM penyewaan WHERE id_kamar = ? AND status_pemesanan = 'Aktif'")) {
            ps.setInt(1, idKamar);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public List<KamarBase> cariKamar(String keyword) throws SQLException {
        List<KamarBase> list = new ArrayList<>();
        String sql = baseSelectQuery() +
                     "WHERE k.nomor_kamar LIKE ? OR k.fasilitas LIKE ? OR kat.nama_kategori LIKE ? " +
                     "ORDER BY k.nomor_kamar ASC";
        String pattern = "%" + keyword + "%";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToKamar(rs));
                }
            }
        }
        return list;
    }

    public List<KamarBase> cariKamar(double maxHarga) throws SQLException {
        List<KamarBase> list = new ArrayList<>();
        for (KamarBase kamar : getAllKamar()) {
            if (kamar.hitungBiayaBulanan() <= maxHarga) {
                list.add(kamar);
            }
        }
        list.sort(Comparator.comparingDouble(KamarBase::hitungBiayaBulanan));
        return list;
    }
}
