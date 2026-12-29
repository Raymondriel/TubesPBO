package dao;

import contracts.ICrud;
import exception.KostopiaException;
import model.Pengeluaran;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DbPengeluaran implements ICrud<Pengeluaran> {
    @Override
    public List<Pengeluaran> getAll() throws SQLException {
        List<Pengeluaran> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM pengeluaran ORDER BY tanggal_pengeluaran DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int kamar = rs.getInt("id_kamar");
                Integer idKamar = rs.wasNull() ? null : kamar;
                list.add(new Pengeluaran(rs.getInt("id_pengeluaran"), rs.getInt("id_user"), idKamar,
                    rs.getString("kategori_pengeluaran"), rs.getDate("tanggal_pengeluaran"),
                    rs.getDouble("jumlah"), rs.getString("keterangan")));
            }
        }
        return list;
    }

    @Override
    public void tambah(Pengeluaran p) throws SQLException {
        Db.jalankan("INSERT INTO pengeluaran (id_user, id_kamar, kategori_pengeluaran, tanggal_pengeluaran, jumlah, keterangan) "
            + "VALUES (?, ?, ?, ?, ?, ?)",
            p.getIdUser(), p.getIdKamar(), p.getKategori(), p.getTanggal(), p.getJumlah(), p.getKeterangan());
    }

    @Override
    public void ubah(Pengeluaran p) throws SQLException {
        Db.jalankan("UPDATE pengeluaran SET id_kamar = ?, kategori_pengeluaran = ?, tanggal_pengeluaran = ?, "
            + "jumlah = ?, keterangan = ? WHERE id_pengeluaran = ?",
            p.getIdKamar(), p.getKategori(), p.getTanggal(), p.getJumlah(), p.getKeterangan(), p.getIdPengeluaran());
    }

    @Override
    public void hapus(int id) throws SQLException {
        Db.jalankan("DELETE FROM pengeluaran WHERE id_pengeluaran = ?", id);
    }

    /** Baris: bulan (yyyy-MM), pemasukan, pengeluaran, laba. */
    public List<Object[]> getLaporanLabaRugi() throws SQLException {
        String sql = "SELECT bulan, SUM(masuk), SUM(keluar) FROM ("
            + "SELECT SUBSTR(tanggal_bayar, 1, 7) AS bulan, jumlah_bayar AS masuk, 0 AS keluar FROM pembayaran pb "
            + "JOIN tagihan t ON t.id_tagihan = pb.id_tagihan WHERE t.status_tagihan = 'Lunas' "
            + "AND pb.id_pembayaran = (SELECT MAX(p2.id_pembayaran) FROM pembayaran p2 WHERE p2.id_tagihan = pb.id_tagihan) "
            + "UNION ALL SELECT SUBSTR(tanggal_pengeluaran, 1, 7), 0, jumlah FROM pengeluaran) x "
            + "GROUP BY bulan ORDER BY bulan";
        List<Object[]> rows = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                double masuk = rs.getDouble(2);
                double keluar = rs.getDouble(3);
                rows.add(new Object[]{rs.getString(1), masuk, keluar, masuk - keluar});
            }
        }
        return rows;
    }
}
