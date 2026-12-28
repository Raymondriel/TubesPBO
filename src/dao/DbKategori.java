package dao;

import contracts.ICrud;
import exception.KostopiaException;
import model.KategoriKamar;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DbKategori implements ICrud<KategoriKamar> {
    @Override
    public List<KategoriKamar> getAll() throws SQLException {
        return new DbKamar().getAllKategori();
    }

    @Override
    public void tambah(KategoriKamar k) throws SQLException {
        Db.jalankan("INSERT INTO kategori_kamar (nama_kategori, deskripsi) VALUES (?, ?)",
            k.getNamaKategori(), k.getDeskripsi());
    }

    @Override
    public void ubah(KategoriKamar k) throws SQLException {
        Db.jalankan("UPDATE kategori_kamar SET nama_kategori = ?, deskripsi = ? WHERE id_kategori = ?",
            k.getNamaKategori(), k.getDeskripsi(), k.getIdKategori());
    }

    @Override
    public void hapus(int id) throws SQLException, KostopiaException {
        try {
            Db.jalankan("DELETE FROM kategori_kamar WHERE id_kategori = ?", id);
        } catch (SQLException e) {
            throw new KostopiaException("Kategori masih dipakai oleh kamar.", e);
        }
    }
}
