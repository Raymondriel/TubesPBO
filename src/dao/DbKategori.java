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
    private static boolean namaBaku(String nama) {
        return "Reguler".equalsIgnoreCase(nama) || "VIP".equalsIgnoreCase(nama);
    }

    private String namaSaatIni(int id) throws SQLException {
        for (KategoriKamar k : getAll()) {
            if (k.getIdKategori() == id) {
                return k.getNamaKategori();
            }
        }
        return null;
    }

    @Override
    public List<KategoriKamar> getAll() throws SQLException {
        return new DbKamar().getAllKategori();
    }

    @Override
    public void tambah(KategoriKamar k) throws SQLException, KostopiaException {
        if (namaBaku(k.getNamaKategori())) {
            throw new KostopiaException("Kategori Reguler dan VIP sudah ada.");
        }
        Db.jalankan("INSERT INTO kategori_kamar (nama_kategori, deskripsi) VALUES (?, ?)",
            k.getNamaKategori(), k.getDeskripsi());
    }

    @Override
    public void ubah(KategoriKamar k) throws SQLException, KostopiaException {
        String lama = namaSaatIni(k.getIdKategori());
        boolean berubah = lama != null && !lama.equalsIgnoreCase(k.getNamaKategori());
        if (berubah && (namaBaku(lama) || namaBaku(k.getNamaKategori()))) {
            throw new KostopiaException("Nama Reguler dan VIP menentukan harga, jadi tidak boleh diganti atau dipakai ulang.");
        }
        Db.jalankan("UPDATE kategori_kamar SET nama_kategori = ?, deskripsi = ? WHERE id_kategori = ?",
            k.getNamaKategori(), k.getDeskripsi(), k.getIdKategori());
    }

    @Override
    public void hapus(int id) throws SQLException, KostopiaException {
        if (namaBaku(namaSaatIni(id))) {
            throw new KostopiaException("Kategori Reguler dan VIP menentukan harga, jadi tidak bisa dihapus.");
        }
        try {
            Db.jalankan("DELETE FROM kategori_kamar WHERE id_kategori = ?", id);
        } catch (SQLException e) {
            throw new KostopiaException("Kategori masih dipakai oleh kamar.", e);
        }
    }
}
