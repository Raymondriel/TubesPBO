package view;

import dao.DbKamar;
import dao.DbPenyewaan;
import dao.DbUser;
import exception.KostopiaException;
import model.AkunUser;
import model.KamarBase;
import model.FasilitasTambahan;
import model.KamarReguler;
import model.KamarVIP;
import model.Pembayaran;
import model.Penyewa;
import model.Penyewaan;
import model.TagihanSewa;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class FramePenyewaan extends JFrame {
    private final DbPenyewaan dbPenyewaan = new DbPenyewaan();
    private final DbKamar dbKamar = new DbKamar();
    private final DbUser dbUser = new DbUser();

    private JComboBox<Penyewa> cbPenyewa;
    private JComboBox<KamarBase> cbKamarTersedia;
    private JTextField txtTglMulai;
    private JTextField txtTglSelesai;
    private final Map<FasilitasTambahan, JCheckBox> pilihanFasilitas =
        new EnumMap<>(FasilitasTambahan.class);
    private JTextField txtTotalPreview;

    private JTextField txtIdTagihan;
    private JTextField txtTotalTagihan;
    private JTextField txtStatusTagihan;
    private JTextField txtJumlahBayar;
    private JComboBox<String> cbMetodeBayar;
    private JTextField txtBuktiBayar;

    private JTable tblTransaksi;
    private DefaultTableModel tableModel;

    private final AkunUser user;

    public FramePenyewaan(AkunUser user, int idKamarDipilih) {
        this.user = user;
        setTitle("Kostopia - Transaksi Penyewaan & Pembayaran");
        setSize(1200, 680);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        initTopPanels();
        initTablePanel();
        loadComboData();
        loadTableData();
        pilihKamar(idKamarDipilih);
        if (!(user instanceof Penyewa)) {
            // Muat ulang saat kembali dari jendela lain (mis. setelah data diubah di Riwayat Pembayaran).
            addWindowFocusListener(new WindowAdapter() {
                @Override
                public void windowGainedFocus(WindowEvent e) {
                    if (e.getOppositeWindow() instanceof JFrame) {
                        loadTableData();
                    }
                }
            });
        }
    }

    private void pilihKamar(int idKamar) {
        if (cbKamarTersedia == null) {
            return;
        }
        for (int i = 0; i < cbKamarTersedia.getItemCount(); i++) {
            if (cbKamarTersedia.getItemAt(i).getIdKamar() == idKamar) {
                cbKamarTersedia.setSelectedIndex(i);
            }
        }
        updatePilihanFasilitasVip();
        updateTotalPreview();
    }

    private void initTopPanels() {
        boolean isPenyewa = user instanceof Penyewa;
        JPanel topContainer = new JPanel(new GridLayout(1, isPenyewa ? 2 : 1, 10, 10));
        topContainer.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        if (isPenyewa) {
            JPanel panelSewa = new JPanel(new BorderLayout(6, 6));
            panelSewa.setBorder(BorderFactory.createTitledBorder("Buat Penyewaan Baru"));

            cbPenyewa = new JComboBox<>();
            cbKamarTersedia = new JComboBox<>();
            cbKamarTersedia.addActionListener(e -> updateTotalPreview());
            txtTglMulai = new JTextField(LocalDate.now().toString());
            txtTglSelesai = new JTextField(LocalDate.now().plusMonths(1).toString());
            JButton btnBuatSewa = new JButton("Proses Penyewaan");
            btnBuatSewa.addActionListener(e -> buatPenyewaan());

            JPanel formSewa = new JPanel(new GridLayout(4, 2, 6, 6));
            formSewa.add(new JLabel("Pilih Penyewa:"));
            formSewa.add(cbPenyewa);
            formSewa.add(new JLabel("Pilih Kamar Tersedia:"));
            formSewa.add(cbKamarTersedia);
            formSewa.add(new JLabel("Tanggal Mulai (YYYY-MM-DD):"));
            formSewa.add(txtTglMulai);
            formSewa.add(new JLabel("Tanggal Selesai (YYYY-MM-DD):"));
            formSewa.add(txtTglSelesai);
            panelSewa.add(formSewa, BorderLayout.NORTH);

            JPanel fasilitasPanel = new JPanel(new GridLayout(2, 3, 4, 2));
            fasilitasPanel.setBorder(BorderFactory.createTitledBorder("Fasilitas Tambahan"));
            for (FasilitasTambahan fasilitas : FasilitasTambahan.values()) {
                JCheckBox pilihan = new JCheckBox(
                    fasilitas.getNama() + " - Rp " + String.format("%,.0f", fasilitas.getHargaBulanan()) + " / bulan");
                pilihan.addActionListener(e -> updateTotalPreview());
                pilihanFasilitas.put(fasilitas, pilihan);
                fasilitasPanel.add(pilihan);
            }
            txtTotalPreview = new JTextField();
            txtTotalPreview.setEditable(false);

            JPanel bawahSewa = new JPanel(new GridLayout(1, 2, 6, 6));
            JPanel totalPanel = new JPanel(new BorderLayout(4, 2));
            totalPanel.add(new JLabel("Total per Bulan:"), BorderLayout.NORTH);
            totalPanel.add(txtTotalPreview, BorderLayout.CENTER);
            bawahSewa.add(totalPanel);
            bawahSewa.add(btnBuatSewa);

            panelSewa.add(fasilitasPanel, BorderLayout.CENTER);
            panelSewa.add(bawahSewa, BorderLayout.SOUTH);
            topContainer.add(panelSewa);
        }

        JPanel panelBayar = new JPanel(new GridLayout(isPenyewa ? 7 : 2, 2, 6, 6));
        panelBayar.setBorder(BorderFactory.createTitledBorder(
            isPenyewa ? "Pembayaran Tagihan" : "Bukti Pembayaran"
        ));

        txtIdTagihan = new JTextField();
        txtIdTagihan.setEditable(false);
        txtTotalTagihan = new JTextField();
        txtTotalTagihan.setEditable(false);
        txtStatusTagihan = new JTextField();
        txtStatusTagihan.setEditable(false);
        txtJumlahBayar = new JTextField();
        cbMetodeBayar = new JComboBox<>(new String[]{"Transfer Bank", "QRIS", "Tunai"});
        txtBuktiBayar = new JTextField();
        txtBuktiBayar.setEditable(false);

        JButton btnUploadBukti = new JButton("Upload Screenshot");
        btnUploadBukti.addActionListener(e -> uploadBuktiPembayaran());

        JButton btnLihatBukti = new JButton("Lihat Bukti");
        btnLihatBukti.addActionListener(e -> lihatBuktiPembayaran());

        JButton btnBayar = new JButton("Bayar Tagihan");
        btnBayar.addActionListener(e -> prosesPembayaran());

        if (isPenyewa) {
            JPanel buktiPanel = new JPanel(new BorderLayout(4, 0));
            buktiPanel.add(txtBuktiBayar, BorderLayout.CENTER);
            buktiPanel.add(btnUploadBukti, BorderLayout.EAST);

            panelBayar.add(new JLabel("ID Tagihan:"));
            panelBayar.add(txtIdTagihan);
            panelBayar.add(new JLabel("Total Tagihan (Rp):"));
            panelBayar.add(txtTotalTagihan);
            panelBayar.add(new JLabel("Status Tagihan:"));
            panelBayar.add(txtStatusTagihan);
            panelBayar.add(new JLabel("Nominal Dibayar (Rp):"));
            panelBayar.add(txtJumlahBayar);
            panelBayar.add(new JLabel("Metode Pembayaran:"));
            panelBayar.add(cbMetodeBayar);
            panelBayar.add(new JLabel("Bukti Pembayaran:"));
            panelBayar.add(buktiPanel);
            panelBayar.add(btnLihatBukti);
            panelBayar.add(btnBayar);
        } else {
            panelBayar.add(new JLabel("File bukti pembayaran:"));
            panelBayar.add(txtBuktiBayar);
            panelBayar.add(new JLabel(""));
            panelBayar.add(btnLihatBukti);
        }

        topContainer.add(panelBayar);
        add(topContainer, BorderLayout.NORTH);
    }

    private void initTablePanel() {
        String[] cols = {
            "ID Sewa", "Penyewa", "No Kamar", "Tgl Mulai", "Tgl Selesai",
            "Status Sewa", "ID Tagihan", "Total Tagihan", "Status Tagihan",
            "Tgl Tagihan", "Jatuh Tempo", "Fasilitas Tambahan", "Bukti Pembayaran"
        };
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblTransaksi = new JTable(tableModel);
        if (user instanceof Penyewa) {
            tblTransaksi.removeColumn(tblTransaksi.getColumnModel().getColumn(12));
        } else {
            tblTransaksi.removeColumn(tblTransaksi.getColumnModel().getColumn(11));
        }
        aturLebarKolom();
        tblTransaksi.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblTransaksi.getSelectedRow();
                if (row >= 0) {
                    if (tableModel.getValueAt(row, 6) == null) {
                        txtIdTagihan.setText("");
                        txtTotalTagihan.setText("");
                        txtStatusTagihan.setText("");
                        txtJumlahBayar.setText("");
                        txtBuktiBayar.setText("");
                        return;
                    }
                    txtIdTagihan.setText(tableModel.getValueAt(row, 6).toString());
                    double totalTagihan = ((Number) tableModel.getValueAt(row, 7)).doubleValue();
                    txtTotalTagihan.setText(formatNominalRupiah(totalTagihan));
                    txtStatusTagihan.setText(tableModel.getValueAt(row, 8).toString());
                    txtJumlahBayar.setText(formatNominalRupiah(totalTagihan));
                    Object bukti = tableModel.getValueAt(row, 12);
                    txtBuktiBayar.setText(bukti == null ? "" : bukti.toString());
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(tblTransaksi);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        add(scrollPane, BorderLayout.CENTER);

        tblTransaksi.getColumnModel().getColumn(7).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object nilai) {
                setText(nilai == null ? "-" : String.format("Rp %,.0f", nilai));
            }
        });
        // Tandai tagihan yang belum lunas setelah jatuh tempo.
        tblTransaksi.getColumnModel().getColumn(tblTransaksi.convertColumnIndexToView(10)).setCellRenderer(
                new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable t, Object nilai, boolean dipilih,
                    boolean fokus, int baris, int kolom) {
                super.getTableCellRendererComponent(t, nilai, dipilih, fokus, baris, kolom);
                int b = t.convertRowIndexToModel(baris);
                boolean telat = nilai instanceof java.sql.Date
                        && "Belum Lunas".equals(t.getModel().getValueAt(b, 8))
                        && !"Batal".equals(t.getModel().getValueAt(b, 5))
                        && ((java.sql.Date) nilai).toLocalDate().isBefore(LocalDate.now());
                setText(nilai == null ? "-" : nilai + (telat ? " (Telat)" : ""));
                setForeground(telat ? java.awt.Color.RED
                        : dipilih ? t.getSelectionForeground() : t.getForeground());
                return this;
            }
        });
        if (!(user instanceof Penyewa)) {
            JPanel aksiTagihan = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
            aksiTagihan.setBorder(BorderFactory.createTitledBorder("Tagihan"));
            JPanel aksiSewa = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
            aksiSewa.setBorder(BorderFactory.createTitledBorder("Sewa"));
            tombolAksi(aksiTagihan, "Konfirmasi Lunas", 6, id -> {
                if (JOptionPane.showConfirmDialog(this,
                        "Tetapkan tagihan ini sebagai sudah lunas?",
                        "Konfirmasi Pemilik", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    dbPenyewaan.ubahStatusTagihan(id, "Lunas");
                }
            });
            tombolAksi(aksiTagihan, "Tandai Belum Lunas", 6, id -> {
                if (JOptionPane.showConfirmDialog(this,
                        "Tetapkan tagihan ini sebagai belum lunas?",
                        "Konfirmasi Pemilik", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    dbPenyewaan.ubahStatusTagihan(id, "Belum Lunas");
                }
            });
            tombolAksi(aksiSewa, "Selesaikan Sewa", 0, id -> konfirmasiAkhiri(id, "Selesai", "Selesaikan"));
            tombolAksi(aksiSewa, "Batalkan Sewa", 0, id -> konfirmasiAkhiri(id, "Batal", "Batalkan"));
            tombolAksi(aksiSewa, "Ubah Tgl Selesai", 0, id -> {
                String t = JOptionPane.showInputDialog(this, "Tanggal selesai baru (YYYY-MM-DD):");
                if (t != null) {
                    dbPenyewaan.ubahTanggalSelesai(id, util.Isian.tanggal(t));
                }
            });
            tombolAksi(aksiSewa, "Hapus Sewa", 0, id -> {
                if (JOptionPane.showConfirmDialog(this, "Hapus sewa beserta tagihan dan pembayarannya?",
                        "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    dbPenyewaan.hapusSewa(id);
                }
            });
            JPanel bawah = new JPanel(new GridLayout(1, 2, 8, 0));
            bawah.setBorder(BorderFactory.createEmptyBorder(0, 10, 8, 10));
            bawah.add(aksiSewa);
            bawah.add(aksiTagihan);
            add(bawah, BorderLayout.SOUTH);
        }
    }

    private void konfirmasiAkhiri(int idSewa, String status, String kata)
            throws SQLException, KostopiaException {
        String pesan = kata + " sewa ini? Tindakan ini tidak bisa dikembalikan.";
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            if ((Integer) tableModel.getValueAt(i, 0) == idSewa && "Belum Lunas".equals(tableModel.getValueAt(i, 8))) {
                pesan += "\nPerhatian: masih ada tagihan Belum Lunas pada sewa ini.";
                break;
            }
        }
        if (JOptionPane.showConfirmDialog(this, pesan, "Konfirmasi", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION) {
            dbPenyewaan.akhiriSewa(idSewa, status);
        }
    }

    private void aturLebarKolom() {
        // Indeks memakai model, sehingga tetap benar walau ada kolom yang disembunyikan.
        int[] lebar = {55, 110, 75, 85, 85, 75, 70, 95, 90, 85, 130, 160, 220};
        for (int i = 0; i < tblTransaksi.getColumnCount(); i++) {
            javax.swing.table.TableColumn kolom = tblTransaksi.getColumnModel().getColumn(i);
            kolom.setPreferredWidth(lebar[kolom.getModelIndex()]);
            if (kolom.getModelIndex() == 12) {
                kolom.setCellRenderer(new NamaFileRenderer());
            }
        }
    }

    private interface Aksi {
        void jalankan(int id) throws SQLException, KostopiaException;
    }

    private void tombolAksi(JPanel panel, String teks, int kolomId, Aksi aksi) {
        JButton b = new JButton(teks);
        b.addActionListener(e -> {
            int row = tblTransaksi.getSelectedRow();
            // ID diambil dari model baris terpilih.
            Object id = row < 0 ? null
                : tableModel.getValueAt(tblTransaksi.convertRowIndexToModel(row), kolomId);
            if (id == null) {
                JOptionPane.showMessageDialog(this, "Pilih baris yang sesuai pada tabel.");
                return;
            }
            try {
                aksi.jalankan((Integer) id);
                loadComboData();
                loadTableData();
            } catch (KostopiaException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Aturan Bisnis", JOptionPane.WARNING_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, "Periksa isian (angka, atau tanggal YYYY-MM-DD).");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Kesalahan database: " + ex.getMessage());
            }
        });
        panel.add(b);
    }

    private void loadComboData() {
        if (!(user instanceof Penyewa)) {
            return;
        }
        try {
            cbPenyewa.removeAllItems();
            for (Penyewa p : dbUser.getAllPenyewa()) {
                // Penyewa hanya boleh menyewa atas namanya sendiri.
                if (!(user instanceof Penyewa) || p.getIdUser() == user.getIdUser()) {
                    cbPenyewa.addItem(p);
                }
            }

            cbKamarTersedia.removeAllItems();
            for (KamarBase k : dbKamar.getKamarTersedia()) {
                cbKamarTersedia.addItem(k);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data combo: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadTableData() {
        try {
            List<Object[]> rows = (user instanceof Penyewa)
                ? dbPenyewaan.getDaftarPenyewaanDanTagihan(user.getIdUser())
                : dbPenyewaan.getDaftarPenyewaanDanTagihan();
            tableModel.setRowCount(0);
            txtIdTagihan.setText("");
            txtTotalTagihan.setText("");
            txtStatusTagihan.setText("");
            txtJumlahBayar.setText("");
            txtBuktiBayar.setText("");
            for (Object[] r : rows) {
                tableModel.addRow(r);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data transaksi: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateTotalPreview() {
        if (txtTotalPreview == null) {
            return;
        }
        KamarBase kamar = (KamarBase) cbKamarTersedia.getSelectedItem();
        if (kamar == null) {
            txtTotalPreview.setText("");
            return;
        }
        updatePilihanFasilitasVip();
        boolean vip = kamar instanceof KamarVIP;
        Set<FasilitasTambahan> terpilih = EnumSet.noneOf(FasilitasTambahan.class);
        for (Map.Entry<FasilitasTambahan, JCheckBox> entry : pilihanFasilitas.entrySet()) {
            if (entry.getValue().isSelected()) {
                terpilih.add(entry.getKey());
            }
        }
        String daftar = FasilitasTambahan.keDaftar(terpilih);
        double total = (vip ? KamarVIP.HARGA_DASAR : KamarReguler.HARGA_DASAR)
            + FasilitasTambahan.hitungBiayaBulanan(daftar, vip);
        txtTotalPreview.setText(String.format("Rp %,.0f / bulan", total));
    }

    private void updatePilihanFasilitasVip() {
        if (cbKamarTersedia == null) {
            return;
        }
        KamarBase kamar = (KamarBase) cbKamarTersedia.getSelectedItem();
        boolean vip = kamar instanceof KamarVIP;
        for (Map.Entry<FasilitasTambahan, JCheckBox> entry : pilihanFasilitas.entrySet()) {
            JCheckBox pilihan = entry.getValue();
            if (vip && entry.getKey().isTermasukVip()) {
                pilihan.setSelected(false);
                pilihan.setEnabled(false);
                pilihan.setText(entry.getKey().getNama() + " - Sudah termasuk VIP");
            } else {
                pilihan.setEnabled(true);
                pilihan.setText(entry.getKey().getNama() + " - Rp "
                    + String.format("%,.0f", entry.getKey().getHargaBulanan()) + " / bulan");
            }
        }
    }

    private void buatPenyewaan() {
        try {
            Penyewa penyewa = (Penyewa) cbPenyewa.getSelectedItem();
            KamarBase kamar = (KamarBase) cbKamarTersedia.getSelectedItem();
            if (penyewa == null || kamar == null) {
                JOptionPane.showMessageDialog(this, "Penyewa dan kamar tersedia harus dipilih.");
                return;
            }
            Date tglPesan = Date.valueOf(LocalDate.now());
            Date tglMulai = util.Isian.tanggal(txtTglMulai.getText());
            Date tglSelesai = util.Isian.tanggal(txtTglSelesai.getText());
            if (tglMulai.toLocalDate().isBefore(LocalDate.now())) {
                JOptionPane.showMessageDialog(this, "Tanggal mulai tidak boleh sebelum hari ini.",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            LocalDate batasMulai = LocalDate.now().plusMonths(2);
            if (tglMulai.toLocalDate().isAfter(batasMulai)) {
                JOptionPane.showMessageDialog(this, "Tanggal mulai paling lambat " + batasMulai + " (2 bulan dari hari ini).",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String fasilitasPilihan = "";
            if (user instanceof Penyewa) {
                Set<FasilitasTambahan> terpilih = EnumSet.noneOf(FasilitasTambahan.class);
                for (Map.Entry<FasilitasTambahan, JCheckBox> entry : pilihanFasilitas.entrySet()) {
                    if (entry.getValue().isSelected()) {
                        terpilih.add(entry.getKey());
                    }
                }
                fasilitasPilihan = FasilitasTambahan.keDaftar(terpilih);

                boolean vip = kamar instanceof model.KamarVIP;
                kamar = vip
                    ? new KamarVIP(kamar.getIdKamar(), kamar.getPemilik(), kamar.getKategori(),
                        kamar.getNomorKamar(), kamar.getStatusKamar(), fasilitasPilihan)
                    : new KamarReguler(kamar.getIdKamar(), kamar.getPemilik(), kamar.getKategori(),
                        kamar.getNomorKamar(), kamar.getStatusKamar(), fasilitasPilihan);
            }

            Penyewaan penyewaan = new Penyewaan(0, penyewa, kamar, tglPesan, tglMulai, tglSelesai,
                "Aktif");
            dbPenyewaan.buatPenyewaan(penyewaan);

            JOptionPane.showMessageDialog(this,
                String.format("Penyewaan berhasil! Tagihan otomatis diterbitkan sebesar Rp %,.0f.",
                    penyewaan.getTagihan().getTotalTagihan()));
            loadComboData();
            loadTableData();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Format tanggal harus YYYY-MM-DD.", "Validasi", JOptionPane.WARNING_MESSAGE);
        } catch (KostopiaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Aturan Bisnis", JOptionPane.WARNING_MESSAGE);
            loadComboData(); // daftar kamar mungkin sudah berubah
        }
    }

    private void uploadBuktiPembayaran() {
        if ("Lunas".equalsIgnoreCase(txtStatusTagihan.getText().trim())) {
            JOptionPane.showMessageDialog(this, "Tagihan sudah Lunas, bukti pembayaran tidak bisa diganti.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih Screenshot Bukti Pembayaran");
        chooser.setFileFilter(new FileNameExtensionFilter("File Gambar (JPG, PNG, GIF)", "jpg", "jpeg", "png", "gif"));

        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = chooser.getSelectedFile();
            try {
                Path uploadDir = getDirektoriBuktiPembayaran();
                Files.createDirectories(uploadDir);

                String fileName = "bukti_" + System.currentTimeMillis() + "_" + selectedFile.getName();
                Path targetPath = uploadDir.resolve(fileName);
                Files.copy(selectedFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);

                String pathTersimpan = targetPath.toAbsolutePath().normalize().toString();
                txtBuktiBayar.setText(pathTersimpan);
                JOptionPane.showMessageDialog(this, "Bukti siap dikirim. Klik Bayar Tagihan.");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Gagal menyimpan file gambar: " + e.getMessage(),
                    "Error Upload", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void lihatBuktiPembayaran() {
        String pathStr = txtBuktiBayar.getText().trim();
        if (pathStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Transaksi ini belum memiliki bukti pembayaran.");
            return;
        }
        Path file = resolvePathBukti(pathStr);
        if (!Files.isRegularFile(file)) {
            JOptionPane.showMessageDialog(this,
                "File bukti tidak ditemukan di perangkat ini: " + pathStr
                    + "\nUpload ulang bukti pembayaran jika file aslinya masih tersedia.",
                "Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            BufferedImage image = ImageIO.read(file.toFile());
            if (image == null) {
                JOptionPane.showMessageDialog(this, "File bukti bukan gambar yang dapat ditampilkan.",
                    "Info", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Image scaled = image.getScaledInstance(380, -1, Image.SCALE_SMOOTH);
            JOptionPane.showMessageDialog(this, new JLabel(new ImageIcon(scaled)),
                "Preview Bukti Pembayaran", JOptionPane.PLAIN_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Gagal membaca file bukti: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Path getDirektoriBuktiPembayaran() {
        return Paths.get(System.getProperty("user.home"), ".kostopia", "uploads", "bukti_pembayaran");
    }

    private Path resolvePathBukti(String pathStr) {
        Path path = Paths.get(pathStr);
        if (path.isAbsolute()) {
            return path.normalize();
        }

        Path dariDirektoriKerja = Paths.get("").toAbsolutePath().resolve(path).normalize();
        if (Files.isRegularFile(dariDirektoriKerja)) {
            return dariDirektoriKerja;
        }
        return getDirektoriBuktiPembayaran().resolve(path.getFileName()).normalize();
    }

    private void prosesPembayaran() {
        try {
            if (txtIdTagihan.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Pilih baris tagihan pada tabel terlebih dahulu.");
                return;
            }
            int idTagihan = Integer.parseInt(txtIdTagihan.getText().trim());
            double totalTagihan = parseNominalRupiah(txtTotalTagihan.getText());
            String statusTagihan = txtStatusTagihan.getText().trim();
            double jumlahBayar = parseNominalRupiah(txtJumlahBayar.getText());
            String metode = (String) cbMetodeBayar.getSelectedItem();
            String bukti = txtBuktiBayar.getText().trim();

            TagihanSewa tagihan = new TagihanSewa(idTagihan, 0, Date.valueOf(LocalDate.now()),
                Date.valueOf(LocalDate.now()), totalTagihan, statusTagihan);
            Pembayaran pembayaran = new Pembayaran(0, idTagihan, Date.valueOf(LocalDate.now()),
                jumlahBayar, metode, bukti);

            dbPenyewaan.prosesPembayaran(tagihan, pembayaran);
            JOptionPane.showMessageDialog(this,
                "Bukti pembayaran berhasil dikirim. Status tetap Belum Lunas sampai dikonfirmasi pemilik.");
            loadTableData();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Masukkan nominal berupa angka, misalnya 11400000 atau 11.400.000.",
                "Validasi", JOptionPane.WARNING_MESSAGE);
        } catch (KostopiaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Aturan Bisnis", JOptionPane.WARNING_MESSAGE);
        }
    }

    private String formatNominalRupiah(double nominal) {
        return String.format("%,.0f", nominal);
    }

    private double parseNominalRupiah(String nominal) {
        String nilai = nominal.trim().replace("Rp", "").replace("rp", "").replace(" ", "");
        if (nilai.matches("\\d{1,3}(\\.\\d{3})+")) {
            nilai = nilai.replace(".", "");
        } else if (nilai.matches("\\d{1,3}(,\\d{3})+")) {
            nilai = nilai.replace(",", "");
        }
        if (!nilai.matches("\\d+(\\.\\d+)?([eE][+-]?\\d+)?")) {
            throw new NumberFormatException("Format nominal tidak valid.");
        }
        double hasil = Double.parseDouble(nilai);
        if (!Double.isFinite(hasil)) {
            throw new NumberFormatException("Nominal harus berupa angka terbatas.");
        }
        return hasil;
    }
}
