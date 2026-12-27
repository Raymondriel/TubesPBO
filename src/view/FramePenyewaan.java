package view;

import dao.DbKamar;
import dao.DbPenyewaan;
import dao.DbUser;
import exception.KostopiaException;
import model.AkunUser;
import model.KamarBase;
import model.Pembayaran;
import model.Penyewa;
import model.Penyewaan;
import model.TagihanSewa;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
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
import java.awt.GridLayout;
import java.awt.Image;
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
import java.util.List;

public class FramePenyewaan extends JFrame {
    private final DbPenyewaan dbPenyewaan = new DbPenyewaan();
    private final DbKamar dbKamar = new DbKamar();
    private final DbUser dbUser = new DbUser();

    private JComboBox<Penyewa> cbPenyewa;
    private JComboBox<KamarBase> cbKamarTersedia;
    private JTextField txtTglMulai;
    private JTextField txtTglSelesai;

    private JTextField txtIdTagihan;
    private JTextField txtTotalTagihan;
    private JTextField txtStatusTagihan;
    private JTextField txtJumlahBayar;
    private JComboBox<String> cbMetodeBayar;
    private JTextField txtBuktiBayar;

    private JTable tblTransaksi;
    private DefaultTableModel tableModel;
    private final AkunUser currentUser;

    public FramePenyewaan() {
        this(null);
    }

    public FramePenyewaan(AkunUser user) {
        this.currentUser = user;
        setTitle("Kostopia - Transaksi Penyewaan & Pembayaran");
        setSize(980, 620);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        initTopPanels();
        initTablePanel();
        loadComboData();
        loadTableData();
    }

    private void initTopPanels() {
        JPanel topContainer = new JPanel(new GridLayout(1, 2, 10, 10));
        topContainer.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        JPanel panelSewa = new JPanel(new GridLayout(5, 2, 6, 6));
        panelSewa.setBorder(BorderFactory.createTitledBorder("Buat Penyewaan Baru"));

        cbPenyewa = new JComboBox<>();
        cbKamarTersedia = new JComboBox<>();
        txtTglMulai = new JTextField(LocalDate.now().toString());
        txtTglSelesai = new JTextField(LocalDate.now().plusMonths(1).toString());
        JButton btnBuatSewa = new JButton("Proses Penyewaan");
        btnBuatSewa.addActionListener(e -> buatPenyewaan());

        panelSewa.add(new JLabel("Pilih Penyewa:"));
        panelSewa.add(cbPenyewa);
        panelSewa.add(new JLabel("Pilih Kamar Tersedia:"));
        panelSewa.add(cbKamarTersedia);
        panelSewa.add(new JLabel("Tanggal Mulai (YYYY-MM-DD):"));
        panelSewa.add(txtTglMulai);
        panelSewa.add(new JLabel("Tanggal Selesai (YYYY-MM-DD):"));
        panelSewa.add(txtTglSelesai);
        panelSewa.add(new JLabel(""));
        panelSewa.add(btnBuatSewa);

        JPanel panelBayar = new JPanel(new GridLayout(7, 2, 6, 6));
        panelBayar.setBorder(BorderFactory.createTitledBorder("Pembayaran Tagihan"));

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

        JPanel buktiPanel = new JPanel(new BorderLayout(4, 0));
        buktiPanel.add(txtBuktiBayar, BorderLayout.CENTER);
        buktiPanel.add(btnUploadBukti, BorderLayout.EAST);

        JButton btnBayar = new JButton("Bayar Tagihan");
        btnBayar.addActionListener(e -> prosesPembayaran());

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

        topContainer.add(panelSewa);
        topContainer.add(panelBayar);
        add(topContainer, BorderLayout.NORTH);
    }

    private void initTablePanel() {
        String[] cols = {
            "ID Sewa", "Penyewa", "No Kamar", "Tgl Mulai", "Tgl Selesai",
            "Status Sewa", "ID Tagihan", "Total Tagihan", "Status Tagihan",
            "Tgl Tagihan", "Jatuh Tempo"
        };
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblTransaksi = new JTable(tableModel);
        tblTransaksi.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblTransaksi.getSelectedRow();
                if (row >= 0) {
                    txtIdTagihan.setText(tableModel.getValueAt(row, 6).toString());
                    txtTotalTagihan.setText(tableModel.getValueAt(row, 7).toString());
                    txtStatusTagihan.setText(tableModel.getValueAt(row, 8).toString());
                    txtJumlahBayar.setText(tableModel.getValueAt(row, 7).toString());
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(tblTransaksi);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        add(scrollPane, BorderLayout.CENTER);
    }

    private void loadComboData() {
        try {
            cbPenyewa.removeAllItems();
            for (Penyewa p : dbUser.getAllPenyewa()) {
                cbPenyewa.addItem(p);
                if (currentUser != null && "Penyewa".equalsIgnoreCase(currentUser.getRole())
                        && p.getIdUser() == currentUser.getIdUser()) {
                    cbPenyewa.setSelectedItem(p);
                }
            }
            if (currentUser != null && "Penyewa".equalsIgnoreCase(currentUser.getRole())) {
                cbPenyewa.setEnabled(false);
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
            List<Object[]> rows = dbPenyewaan.getDaftarPenyewaanDanTagihan();
            tableModel.setRowCount(0);
            for (Object[] r : rows) {
                tableModel.addRow(r);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data transaksi: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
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
            Date tglMulai = Date.valueOf(txtTglMulai.getText().trim());
            Date tglSelesai = Date.valueOf(txtTglSelesai.getText().trim());

            Penyewaan penyewaan = new Penyewaan(0, penyewa, kamar, tglPesan, tglMulai, tglSelesai, "Aktif");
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
        }
    }

    private void uploadBuktiPembayaran() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih Screenshot Bukti Pembayaran");
        chooser.setFileFilter(new FileNameExtensionFilter("File Gambar (JPG, PNG, GIF)", "jpg", "jpeg", "png", "gif"));

        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = chooser.getSelectedFile();
            try {
                Path uploadDir = Paths.get("uploads", "bukti_pembayaran");
                Files.createDirectories(uploadDir);

                String fileName = "bukti_" + System.currentTimeMillis() + "_" + selectedFile.getName();
                Path targetPath = uploadDir.resolve(fileName);
                Files.copy(selectedFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);

                txtBuktiBayar.setText(targetPath.toString());
                JOptionPane.showMessageDialog(this, "Screenshot bukti pembayaran berhasil diupload!");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Gagal menyimpan file gambar: " + e.getMessage(),
                    "Error Upload", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void lihatBuktiPembayaran() {
        String pathStr = txtBuktiBayar.getText().trim();
        if (pathStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Belum ada bukti pembayaran yang dipilih.");
            return;
        }
        File file = new File(pathStr);
        if (!file.exists()) {
            JOptionPane.showMessageDialog(this, "File gambar tidak ditemukan: " + pathStr,
                "Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        ImageIcon icon = new ImageIcon(file.getAbsolutePath());
        Image scaled = icon.getImage().getScaledInstance(380, -1, Image.SCALE_SMOOTH);
        JOptionPane.showMessageDialog(this, new JLabel(new ImageIcon(scaled)),
            "Preview Bukti Pembayaran", JOptionPane.PLAIN_MESSAGE);
    }

    private void prosesPembayaran() {
        try {
            if (txtIdTagihan.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Pilih baris tagihan pada tabel terlebih dahulu.");
                return;
            }
            int idTagihan = Integer.parseInt(txtIdTagihan.getText().trim());
            double totalTagihan = Double.parseDouble(txtTotalTagihan.getText().trim());
            String statusTagihan = txtStatusTagihan.getText().trim();
            double jumlahBayar = Double.parseDouble(txtJumlahBayar.getText().trim());
            String metode = (String) cbMetodeBayar.getSelectedItem();
            String bukti = txtBuktiBayar.getText().trim();

            TagihanSewa tagihan = new TagihanSewa(idTagihan, 0, Date.valueOf(LocalDate.now()),
                Date.valueOf(LocalDate.now()), totalTagihan, statusTagihan);
            Pembayaran pembayaran = new Pembayaran(0, idTagihan, Date.valueOf(LocalDate.now()),
                jumlahBayar, metode, bukti);

            dbPenyewaan.prosesPembayaran(tagihan, pembayaran);
            JOptionPane.showMessageDialog(this, "Pembayaran berhasil dicatat dan tagihan berstatus Lunas.");
            loadTableData();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Nominal bayar harus berupa angka yang valid.", "Validasi", JOptionPane.WARNING_MESSAGE);
        } catch (KostopiaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Aturan Bisnis", JOptionPane.WARNING_MESSAGE);
        }
    }
}
