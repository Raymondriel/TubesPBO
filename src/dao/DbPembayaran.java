package dao;

import contracts.ICrud;
import exception.KostopiaException;
import model.Pembayaran;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DbPembayaran implements ICrud<Pembayaran> {
    @Override
    public List<Pembayaran> getAll() throws SQLException {
        List<Pembayaran> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM pembayaran ORDER BY id_pembayaran DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Pembayaran(rs.getInt("id_pembayaran"), rs.getInt("id_tagihan"), rs.getDate("tanggal_bayar"),
                    rs.getDouble("jumlah_bayar"), rs.getString("metode_pembayaran"), rs.getString("bukti_pembayaran")));
            }
        }
        return list;
    }

    @Override
    public void tambah(Pembayaran p) throws KostopiaException {
        throw new KostopiaException("Tambah pembayaran lewat menu Sewa & Tagihan (tombol Bayar Tagihan).");
    }

    @Override
    public void ubah(Pembayaran p) throws SQLException {
        Db.jalankan("UPDATE pembayaran SET tanggal_bayar = ?, metode_pembayaran = ?, bukti_pembayaran = ? "
            + "WHERE id_pembayaran = ?",
            p.getTanggalBayar(), p.getMetodePembayaran(), p.getBuktiPembayaran(), p.getIdPembayaran());
    }

    @Override
    public void hapus(int id) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Integer idTagihan = null;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT id_tagihan FROM pembayaran WHERE id_pembayaran = ?")) {
                    ps.setInt(1, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            idTagihan = rs.getInt(1);
                        }
                    }
                }
                if (idTagihan == null) {
                    conn.commit();
                    return;
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT id_tagihan FROM tagihan WHERE id_tagihan = ? FOR UPDATE")) {
                    ps.setInt(1, idTagihan);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Tagihan terkait pembayaran tidak ditemukan.");
                        }
                    }
                }
                Db.jalankan(conn, "DELETE FROM pembayaran WHERE id_pembayaran = ?", id);
                Db.jalankan(conn, "UPDATE tagihan SET status_tagihan = CASE "
                    + "WHEN COALESCE((SELECT SUM(jumlah_bayar) FROM pembayaran WHERE id_tagihan = ?), 0) "
                    + ">= total_tagihan THEN 'Lunas' ELSE 'Belum Lunas' END WHERE id_tagihan = ?",
                    idTagihan, idTagihan);
                conn.commit();
            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        }
    }
}
