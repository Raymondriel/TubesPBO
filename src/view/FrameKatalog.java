package view;

import dao.DbKamar;
import model.AkunUser;
import model.KamarBase;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Daftar kamar tersedia untuk penyewa yang sudah login. */
public class FrameKatalog extends JFrame {
    private final DbKamar dbKamar = new DbKamar();
    private final AkunUser user;
    private final List<KamarBase> daftar = new ArrayList<>();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Nomor Kamar", "Kategori", "Biaya per Bulan",
                "Fasilitas Termasuk", "Fasilitas Tambahan"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(tableModel);

    public FrameKatalog(AkunUser user) {
        this.user = user;
        setTitle("Kostopia - Kamar Tersedia");
        setSize(1050, 460);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        JPanel tombol = new JPanel();
        JButton btnSewa = new JButton("Sewa Kamar Ini");
        btnSewa.addActionListener(e -> sewa());
        tombol.add(btnSewa);
        tombol.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        add(tombol, BorderLayout.SOUTH);

        muatData();
    }

    private void muatData() {
        try {
            for (KamarBase k : dbKamar.getKamarTersedia()) {
                daftar.add(k);
                tableModel.addRow(new Object[]{
                    k.getNomorKamar(),
                    k.getKategori().getNamaKategori(),
                    String.format("Rp %,.0f", k.hitungBiayaBulanan()),
                    k.getFasilitasDasar(),
                    k.getFasilitas() == null || k.getFasilitas().trim().isEmpty()
                        ? "-" : k.getFasilitas()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat kamar: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void sewa() {
        int row = tabel.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih kamar pada tabel terlebih dahulu.");
            return;
        }
        int idKamar = daftar.get(row).getIdKamar();
        new FramePenyewaan(user, idKamar).setVisible(true);
        dispose();
    }
}
