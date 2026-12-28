package view;

import dao.DbKategori;
import model.KategoriKamar;
import exception.KostopiaException;

import javax.swing.JTextField;

public class FrameKategori extends FrameCrud<KategoriKamar> {
    private final JTextField txtNama = new JTextField();
    private final JTextField txtDeskripsi = new JTextField();

    public FrameKategori() {
        super("Kategori Kamar", new DbKategori());
        baris("Nama Kategori:", txtNama);
        baris("Deskripsi:", txtDeskripsi);
        susun("ID", "Nama Kategori", "Deskripsi");
    }

    @Override
    protected Object[] keBaris(KategoriKamar k) {
        return new Object[]{k.getIdKategori(), k.getNamaKategori(), k.getDeskripsi()};
    }

    @Override
    protected int idDari(KategoriKamar k) {
        return k.getIdKategori();
    }

    @Override
    protected void isiForm(KategoriKamar k) {
        txtNama.setText(k.getNamaKategori());
        txtDeskripsi.setText(k.getDeskripsi());
    }

    @Override
    protected KategoriKamar bacaForm(KategoriKamar lama) throws KostopiaException {
        return new KategoriKamar(lama == null ? 0 : lama.getIdKategori(), wajib(txtNama.getText()),
            txtDeskripsi.getText().trim());
    }

    @Override
    protected void kosongkan() {
        txtNama.setText("");
        txtDeskripsi.setText("");
    }
}
