package view;

import dao.DbPembayaran;
import model.Pembayaran;
import exception.KostopiaException;

import javax.swing.JTextField;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.Image;
import java.io.File;
import java.sql.Date;

public class FramePembayaran extends FrameCrud<Pembayaran> {
    private final JTextField txtTanggal = new JTextField();
    private final JComboBox<String> cbMetode = new JComboBox<>(new String[]{"Transfer Bank", "QRIS", "Tunai"});
    private final JTextField txtBukti = new JTextField();

    public FramePembayaran() {
        super("Riwayat Pembayaran", new DbPembayaran());
        baris("Tanggal Bayar (YYYY-MM-DD):", txtTanggal);
        baris("Metode:", cbMetode);
        baris("File Bukti:", txtBukti);
        susun("ID", "ID Tagihan", "Tanggal", "Jumlah", "Metode", "Bukti");
    }

    @Override
    protected void tombolTambahan(JPanel panel) {
        JButton lihat = new JButton("Lihat Bukti");
        lihat.addActionListener(e -> {
            File file = new File(txtBukti.getText().trim());
            if (!file.isFile()) {
                JOptionPane.showMessageDialog(this, "File bukti tidak ditemukan di komputer ini.");
                return;
            }
            Image kecil = new ImageIcon(file.getAbsolutePath()).getImage().getScaledInstance(380, -1, Image.SCALE_SMOOTH);
            JOptionPane.showMessageDialog(this, new JLabel(new ImageIcon(kecil)), "Bukti", JOptionPane.PLAIN_MESSAGE);
        });
        panel.add(lihat);
    }

    @Override
    protected Object[] keBaris(Pembayaran p) {
        return new Object[]{p.getIdPembayaran(), p.getIdTagihan(), p.getTanggalBayar(),
            String.format("Rp %,.0f", p.getJumlahBayar()), p.getMetodePembayaran(), p.getBuktiPembayaran()};
    }

    @Override
    protected int idDari(Pembayaran p) {
        return p.getIdPembayaran();
    }

    @Override
    protected void isiForm(Pembayaran p) {
        txtTanggal.setText(p.getTanggalBayar().toString());
        cbMetode.setSelectedItem(p.getMetodePembayaran());
        txtBukti.setText(p.getBuktiPembayaran());
    }

    @Override
    protected Pembayaran bacaForm(Pembayaran lama) throws KostopiaException {
        if (lama == null) {
            throw new KostopiaException("Tambah pembayaran lewat menu Sewa & Tagihan (tombol Bayar Tagihan).");
        }
        return new Pembayaran(lama.getIdPembayaran(), lama.getIdTagihan(), Date.valueOf(wajib(txtTanggal.getText())),
            lama.getJumlahBayar(), (String) cbMetode.getSelectedItem(), txtBukti.getText().trim());
    }

    @Override
    protected void kosongkan() {
        txtTanggal.setText("");
        txtBukti.setText("");
    }
}
