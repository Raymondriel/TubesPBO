package view;

import exception.KostopiaException;
import dao.DbKamar;
import dao.DbUser;
import model.KamarBase;
import model.KamarReguler;
import model.KamarVIP;
import model.KategoriKamar;
import model.FasilitasTambahan;
import model.PemilikKost;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class FrameKamar extends JFrame {
    private final DbKamar dbKamar = new DbKamar();
    private final DbUser dbUser = new DbUser();

    private JTextField txtIdKamar;
    private JComboBox<PemilikKost> cbPemilik;
    private JComboBox<KategoriKamar> cbKategori;
    private JTextField txtNomorKamar;
    private JComboBox<String> cbStatus;
    private JTextField txtHarga;
    private JTextField txtTotalBulanan;
    private JTextField txtCari;
    private final Map<FasilitasTambahan, JCheckBox> pilihanFasilitas =
        new EnumMap<>(FasilitasTambahan.class);
    private final Map<FasilitasTambahan, JLabel> hargaFasilitas =
        new EnumMap<>(FasilitasTambahan.class);
    private JLabel lblFasilitasDasar;

    private JTable tblKamar;
    private DefaultTableModel tableModel;

    public FrameKamar() {
        setTitle("Kostopia");
        setSize(1000, 680);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        initFormPanel();
        initTablePanel();
        loadComboBoxData();
        loadTableData(null);
    }

    private void initFormPanel() {
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        JPanel formPanel = new JPanel(new GridLayout(4, 4, 8, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Data Kamar"));

        txtIdKamar = new JTextField();
        txtIdKamar.setEditable(false);
        cbPemilik = new JComboBox<>();
        cbKategori = new JComboBox<>();
        cbKategori.addActionListener(e -> updateHargaDasar());
        txtNomorKamar = new JTextField();
        cbStatus = new JComboBox<>(new String[]{"Tersedia", "Terisi", "Perbaikan"});
        txtHarga = new JTextField();
        txtHarga.setEditable(false);
        txtTotalBulanan = new JTextField();
        txtTotalBulanan.setEditable(false);

        formPanel.add(new JLabel("ID Kamar:"));
        formPanel.add(txtIdKamar);
        formPanel.add(new JLabel("Pemilik Kost:"));
        formPanel.add(cbPemilik);

        formPanel.add(new JLabel("Kategori Kamar:"));
        formPanel.add(cbKategori);
        formPanel.add(new JLabel("Nomor Kamar:"));
        formPanel.add(txtNomorKamar);

        formPanel.add(new JLabel("Status Kamar:"));
        formPanel.add(cbStatus);
        formPanel.add(new JLabel("Harga Dasar (Rp):"));
        formPanel.add(txtHarga);
        formPanel.add(new JLabel("Total per Bulan (Rp):"));
        formPanel.add(txtTotalBulanan);
        formPanel.add(new JLabel(""));
        formPanel.add(new JLabel(""));

        JPanel daftarFasilitas = new JPanel(new GridLayout(0, 1, 2, 2));
        for (FasilitasTambahan fasilitas : FasilitasTambahan.values()) {
            JCheckBox pilihan = new JCheckBox(fasilitas.getNama());
            pilihan.addActionListener(e -> updateTotalBulanan());
            pilihanFasilitas.put(fasilitas, pilihan);

            JPanel barisFasilitas = new JPanel(new BorderLayout(8, 0));
            barisFasilitas.add(pilihan, BorderLayout.CENTER);
            JLabel harga = new JLabel(String.format("Rp %,.0f / bulan", fasilitas.getHargaBulanan()));
            hargaFasilitas.put(fasilitas, harga);
            barisFasilitas.add(harga, BorderLayout.EAST);
            daftarFasilitas.add(barisFasilitas);
        }

        JPanel fasilitasPanel = new JPanel(new BorderLayout(8, 4));
        fasilitasPanel.setBorder(BorderFactory.createTitledBorder("Fasilitas Tambahan"));
        lblFasilitasDasar = new JLabel();
        fasilitasPanel.add(lblFasilitasDasar, BorderLayout.NORTH);
        fasilitasPanel.add(daftarFasilitas, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnReset = new JButton("Reset");

        txtCari = new JTextField(16);
        JButton btnCariKeyword = new JButton("Cari Keyword");
        JButton btnCariHarga = new JButton("Cari Max Bulanan");
        JButton btnTampilSemua = new JButton("Tampilkan Semua");

        btnTambah.addActionListener(e -> tambahKamar());
        btnUbah.addActionListener(e -> ubahKamar());
        btnHapus.addActionListener(e -> hapusKamar());
        btnReset.addActionListener(e -> resetForm());
        btnCariKeyword.addActionListener(e -> cariByKeyword());
        btnCariHarga.addActionListener(e -> cariByMaxHarga());
        btnTampilSemua.addActionListener(e -> loadTableData(null));

        buttonPanel.add(btnTambah);
        buttonPanel.add(btnUbah);
        buttonPanel.add(btnHapus);
        buttonPanel.add(btnReset);
        buttonPanel.add(new JLabel(" | Cari:"));
        buttonPanel.add(txtCari);
        buttonPanel.add(btnCariKeyword);
        buttonPanel.add(btnCariHarga);
        buttonPanel.add(btnTampilSemua);

        JPanel bottomPanel = new JPanel(new BorderLayout(0, 6));
        bottomPanel.add(fasilitasPanel, BorderLayout.CENTER);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(bottomPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);
    }

    private void initTablePanel() {
        String[] columns = {
            "ID", "Nomor Kamar", "Kategori", "Pemilik", "Status",
            "Harga Dasar", "Biaya Bulanan", "Fasilitas Termasuk", "Fasilitas Tambahan"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblKamar = new JTable(tableModel);
        tblKamar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblKamar.getSelectedRow();
                if (row >= 0) {
                    isiFormDariTabel(row);
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(tblKamar);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        add(scrollPane, BorderLayout.CENTER);
    }

    private void loadComboBoxData() {
        try {
            cbPemilik.removeAllItems();
            for (PemilikKost p : dbUser.getAllPemilik()) {
                cbPemilik.addItem(p);
            }

            cbKategori.removeAllItems();
            for (KategoriKamar k : dbKamar.getAllKategori()) {
                cbKategori.addItem(k);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data master: " + e.getMessage(),
                "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadTableData(List<KamarBase> customList) {
        try {
            List<KamarBase> list = (customList != null) ? customList : dbKamar.getAllKamar();
            tableModel.setRowCount(0);
            for (KamarBase k : list) {
                tableModel.addRow(new Object[]{
                    k.getIdKamar(),
                    k.getNomorKamar(),
                    k.getKategori().getNamaKategori(),
                    k.getPemilik().getNama(),
                    k.getStatusKamar(),
                    String.format("Rp %,.0f", k.getHarga()),
                    String.format("Rp %,.0f", k.hitungBiayaBulanan()),
                    k.getFasilitasDasar(),
                    k.getFasilitas() == null || k.getFasilitas().trim().isEmpty()
                        ? "-" : k.getFasilitas()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data kamar: " + e.getMessage(),
                "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private KamarBase buildKamarFromForm(int idKamar) {
        PemilikKost pemilik = (PemilikKost) cbPemilik.getSelectedItem();
        KategoriKamar kategori = (KategoriKamar) cbKategori.getSelectedItem();
        String nomor = txtNomorKamar.getText().trim();
        String status = (String) cbStatus.getSelectedItem();
        Set<FasilitasTambahan> terpilih = EnumSet.noneOf(FasilitasTambahan.class);
        for (Map.Entry<FasilitasTambahan, JCheckBox> entry : pilihanFasilitas.entrySet()) {
            if (entry.getValue().isSelected()) {
                terpilih.add(entry.getKey());
            }
        }
        String fasilitas = FasilitasTambahan.keDaftar(terpilih);

        if (kategori != null && "VIP".equalsIgnoreCase(kategori.getNamaKategori())) {
            return new KamarVIP(idKamar, pemilik, kategori, nomor, status, fasilitas);
        }
        return new KamarReguler(idKamar, pemilik, kategori, nomor, status, fasilitas);
    }

    private void updateHargaDasar() {
        KategoriKamar kategori = (KategoriKamar) cbKategori.getSelectedItem();
        if (kategori == null) {
            txtHarga.setText("");
            lblFasilitasDasar.setText("Pilih kategori kamar untuk melihat fasilitas yang termasuk.");
            for (Map.Entry<FasilitasTambahan, JCheckBox> entry : pilihanFasilitas.entrySet()) {
                entry.getValue().setEnabled(true);
                hargaFasilitas.get(entry.getKey()).setText(
                    String.format("Rp %,.0f / bulan", entry.getKey().getHargaBulanan())
                );
            }
            updateTotalBulanan();
            return;
        }
        double harga = "VIP".equalsIgnoreCase(kategori.getNamaKategori())
            ? KamarVIP.HARGA_DASAR
            : KamarReguler.HARGA_DASAR;
        boolean vip = "VIP".equalsIgnoreCase(kategori.getNamaKategori());
        txtHarga.setText(String.format("%,.0f", harga));
        lblFasilitasDasar.setText("Termasuk harga dasar: "
            + (vip ? KamarVIP.FASILITAS_DASAR : KamarReguler.FASILITAS_DASAR) + ".");
        for (Map.Entry<FasilitasTambahan, JCheckBox> entry : pilihanFasilitas.entrySet()) {
            boolean termasuk = vip && entry.getKey().isTermasukVip();
            if (termasuk) {
                entry.getValue().setSelected(false);
            }
            entry.getValue().setEnabled(!termasuk);
            hargaFasilitas.get(entry.getKey()).setText(
                termasuk ? "Termasuk harga dasar"
                    : String.format("Rp %,.0f / bulan", entry.getKey().getHargaBulanan())
            );
        }
        updateTotalBulanan();
    }

    private void updateTotalBulanan() {
        KategoriKamar kategori = (KategoriKamar) cbKategori.getSelectedItem();
        if (kategori == null) {
            txtTotalBulanan.setText("");
            return;
        }
        boolean vip = "VIP".equalsIgnoreCase(kategori.getNamaKategori());
        double total = vip
            ? KamarVIP.HARGA_DASAR
            : KamarReguler.HARGA_DASAR;
        for (Map.Entry<FasilitasTambahan, JCheckBox> entry : pilihanFasilitas.entrySet()) {
            if (entry.getValue().isSelected() && (!vip || !entry.getKey().isTermasukVip())) {
                total += entry.getKey().getHargaBulanan();
            }
        }
        txtTotalBulanan.setText(String.format("%,.0f", total));
    }

    private void tambahKamar() {
        try {
            if (txtNomorKamar.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nomor kamar wajib diisi.");
                return;
            }
            KamarBase kamar = buildKamarFromForm(0);
            dbKamar.tambahKamar(kamar);
            JOptionPane.showMessageDialog(this, "Kamar berhasil ditambahkan.");
            resetForm();
            loadTableData(null);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Harga harus berupa angka yang valid.", "Validasi", JOptionPane.WARNING_MESSAGE);
        } catch (KostopiaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Aturan Bisnis", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menambah kamar: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ubahKamar() {
        try {
            if (txtIdKamar.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Pilih baris kamar pada tabel terlebih dahulu.");
                return;
            }
            int id = Integer.parseInt(txtIdKamar.getText().trim());
            KamarBase kamar = buildKamarFromForm(id);
            dbKamar.ubahKamar(kamar);
            JOptionPane.showMessageDialog(this, "Data kamar berhasil diperbarui.");
            resetForm();
            loadTableData(null);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Harga harus berupa angka yang valid.", "Validasi", JOptionPane.WARNING_MESSAGE);
        } catch (KostopiaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Aturan Bisnis", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal mengubah kamar: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusKamar() {
        if (txtIdKamar.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih baris kamar pada tabel terlebih dahulu.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
            "Yakin ingin menghapus kamar " + txtNomorKamar.getText() + "?",
            "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                int id = Integer.parseInt(txtIdKamar.getText().trim());
                dbKamar.hapusKamar(id);
                JOptionPane.showMessageDialog(this, "Kamar berhasil dihapus.");
                resetForm();
                loadTableData(null);
            } catch (KostopiaException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Aturan Bisnis", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus kamar: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void cariByKeyword() {
        try {
            String keyword = txtCari.getText().trim();
            loadTableData(dbKamar.cariKamar(keyword));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal mencari kamar: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cariByMaxHarga() {
        try {
            double maxHarga = Double.parseDouble(txtCari.getText().trim());
            loadTableData(dbKamar.cariKamar(maxHarga));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Masukkan angka nominal maksimal harga pada kolom Cari.", "Validasi", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal mencari kamar: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void isiFormDariTabel(int row) {
        txtIdKamar.setText(tableModel.getValueAt(row, 0).toString());
        txtNomorKamar.setText(tableModel.getValueAt(row, 1).toString());

        String kategoriNama = tableModel.getValueAt(row, 2).toString();
        for (int i = 0; i < cbKategori.getItemCount(); i++) {
            if (cbKategori.getItemAt(i).getNamaKategori().equalsIgnoreCase(kategoriNama)) {
                cbKategori.setSelectedIndex(i);
                break;
            }
        }

        String pemilikNama = tableModel.getValueAt(row, 3).toString();
        for (int i = 0; i < cbPemilik.getItemCount(); i++) {
            if (cbPemilik.getItemAt(i).getNama().equalsIgnoreCase(pemilikNama)) {
                cbPemilik.setSelectedIndex(i);
                break;
            }
        }

        cbStatus.setSelectedItem(tableModel.getValueAt(row, 4).toString());
        updateHargaDasar();
        Object fasilitasValue = tableModel.getValueAt(row, 8);
        String daftarFasilitas = fasilitasValue == null || "-".equals(fasilitasValue)
            ? "" : fasilitasValue.toString();
        Set<FasilitasTambahan> terpilih = FasilitasTambahan.dariDaftar(daftarFasilitas);
        boolean vip = "VIP".equalsIgnoreCase(kategoriNama);
        for (Map.Entry<FasilitasTambahan, JCheckBox> entry : pilihanFasilitas.entrySet()) {
            entry.getValue().setSelected(terpilih.contains(entry.getKey())
                && (!vip || !entry.getKey().isTermasukVip()));
        }
        updateTotalBulanan();
    }

    private void resetForm() {
        txtIdKamar.setText("");
        txtNomorKamar.setText("");
        txtCari.setText("");
        for (JCheckBox pilihan : pilihanFasilitas.values()) {
            pilihan.setSelected(false);
        }
        if (cbPemilik.getItemCount() > 0) cbPemilik.setSelectedIndex(0);
        if (cbKategori.getItemCount() > 0) {
            cbKategori.setSelectedIndex(0);
        } else {
            updateHargaDasar();
        }
        cbStatus.setSelectedIndex(0);
        tblKamar.clearSelection();
    }
}
