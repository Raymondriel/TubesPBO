package view;

import dao.DbKamar;
import dao.DbPengeluaran;
import model.AkunUser;
import model.KamarBase;
import model.Pengeluaran;
import exception.KostopiaException;

import javax.swing.JTextField;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;

public class FramePengeluaran extends FrameCrud<Pengeluaran> {
    private final AkunUser user;
    private final JComboBox<String> cbKamar = new JComboBox<>();
    private final java.util.List<Integer> idKamar = new java.util.ArrayList<>();
    private final JComboBox<String> cbKategori =
        new JComboBox<>(new String[]{"Listrik", "Air", "Internet", "Kebersihan", "Perbaikan", "Lainnya"});
    private final JTextField txtTanggal = new JTextField(LocalDate.now().toString());
    private final JTextField txtJumlah = new JTextField();
    private final JTextField txtKet = new JTextField();

    public FramePengeluaran(AkunUser user) {
        super("Biaya Operasional", new DbPengeluaran());
        this.user = user;
        idKamar.add(null);
        cbKamar.addItem("Umum (seluruh kos)");
        try {
            for (KamarBase k : new DbKamar().getAllKamar()) {
                idKamar.add(k.getIdKamar());
                cbKamar.addItem(k.getNomorKamar());
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat kamar: " + e.getMessage());
        }
        baris("Untuk:", cbKamar);
        baris("Kategori:", cbKategori);
        baris("Tanggal (YYYY-MM-DD):", txtTanggal);
        baris("Jumlah (Rp):", txtJumlah);
        baris("Keterangan:", txtKet);
        susun("ID", "Untuk", "Kategori", "Tanggal", "Jumlah", "Keterangan");
    }

    @Override
    protected Object[] keBaris(Pengeluaran p) {
        return new Object[]{p.getIdPengeluaran(), cbKamar.getItemAt(idKamar.indexOf(p.getIdKamar())),
            p.getKategori(), p.getTanggal(), String.format("Rp %,.0f", p.getJumlah()), p.getKeterangan()};
    }

    @Override
    protected int idDari(Pengeluaran p) {
        return p.getIdPengeluaran();
    }

    @Override
    protected void isiForm(Pengeluaran p) {
        cbKamar.setSelectedIndex(idKamar.indexOf(p.getIdKamar()));
        cbKategori.setSelectedItem(p.getKategori());
        txtTanggal.setText(p.getTanggal().toString());
        txtJumlah.setText(String.format(java.util.Locale.ROOT, "%.0f", p.getJumlah()));
        txtKet.setText(p.getKeterangan());
    }

    @Override
    protected Pengeluaran bacaForm(Pengeluaran lama) throws KostopiaException {
        double jumlah = util.Isian.nominal(wajib(txtJumlah.getText()));
        if (jumlah <= 0) {
            throw new KostopiaException("Jumlah harus lebih dari 0.");
        }
        return new Pengeluaran(lama == null ? 0 : lama.getIdPengeluaran(), user.getIdUser(),
            idKamar.get(cbKamar.getSelectedIndex()), (String) cbKategori.getSelectedItem(),
            util.Isian.tanggal(wajib(txtTanggal.getText())), jumlah, txtKet.getText().trim());
    }

    @Override
    protected void kosongkan() {
        cbKamar.setSelectedIndex(0);
        txtJumlah.setText("");
        txtKet.setText("");
    }
}
