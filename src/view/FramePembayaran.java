package view;

import dao.DbPembayaran;
import model.Pembayaran;
import exception.KostopiaException;

import javax.swing.JTextField;
import javax.swing.JFrame;
import javax.swing.JTable;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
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

    private JButton btnUbah;

    public FramePembayaran() {
        super("Riwayat Pembayaran", new DbPembayaran());
        baris("Tanggal Bayar (YYYY-MM-DD):", txtTanggal);
        baris("Metode:", cbMetode);
        baris("File Bukti:", txtBukti);
        susun("ID", "ID Tagihan", "Tanggal", "Jumlah", "Metode", "Bukti");
        kunciForm();
        // Muat ulang saat kembali dari jendela lain (mis. setelah status diubah di menu transaksi).
        addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowGainedFocus(WindowEvent e) {
                if (e.getOppositeWindow() instanceof JFrame) {
                    selesai();
                }
            }
        });
    }

    @Override
    protected boolean bisaTambah() {
        return false;
    }

    @Override
    protected boolean sebelumUbah(JButton tombol) {
        if (txtTanggal.isEnabled()) {
            return true;
        }
        btnUbah = tombol;
        aktifkanForm(true);
        tombol.setText("Simpan");
        return false;
    }

    @Override
    protected void aturTabel(JTable tabel) {
        int[] lebar = {50, 80, 100, 110, 110, 320};
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
        tabel.getColumnModel().getColumn(5).setCellRenderer(new NamaFileRenderer());
    }

    @Override
    protected void tombolTambahan(JPanel panel) {
        JButton lihat = new JButton("Lihat Bukti");
        lihat.addActionListener(e -> lihatBukti());
        panel.add(lihat);
    }

    private void lihatBukti() {
        try {
            String path = terpilih().getBuktiPembayaran();
            if (path == null || path.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Pembayaran ini belum memiliki bukti.");
                return;
            }
            File file = cariFile(path.trim());
            if (!file.isFile()) {
                JOptionPane.showMessageDialog(this, "File bukti tidak ditemukan di komputer ini: " + path);
                return;
            }
            Image kecil = new ImageIcon(file.getAbsolutePath()).getImage()
                .getScaledInstance(380, -1, Image.SCALE_SMOOTH);
            JOptionPane.showMessageDialog(this, new JLabel(new ImageIcon(kecil)), "Bukti", JOptionPane.PLAIN_MESSAGE);
        } catch (KostopiaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    /** Path lama yang relatif dicari juga di folder upload, sama seperti menu transaksi. */
    private File cariFile(String path) {
        File file = new File(path);
        if (file.isFile()) {
            return file;
        }
        return new File(System.getProperty("user.home") + "/.kostopia/uploads/bukti_pembayaran", file.getName());
    }

    private void aktifkanForm(boolean aktif) {
        txtTanggal.setEnabled(aktif);
        cbMetode.setEnabled(aktif);
        txtBukti.setEnabled(aktif);
    }

    private void kunciForm() {
        aktifkanForm(false);
        if (btnUbah != null) {
            btnUbah.setText("Ubah");
        }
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
        kunciForm();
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
        cbMetode.setSelectedIndex(-1);
        txtBukti.setText("");
        kunciForm();
    }
}
