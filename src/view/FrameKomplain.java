package view;

import dao.DbKomplain;
import dao.DbUser;
import model.AkunUser;
import model.Komplain;
import model.Penyewa;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class FrameKomplain extends JFrame {
    private final DbKomplain dbKomplain = new DbKomplain();
    private final DbUser dbUser = new DbUser();

    private JComboBox<Penyewa> cbPenyewa;
    private JTextField txtJudul;
    private JTextArea txtDeskripsi;

    private JTextField txtIdKomplain;
    private JComboBox<String> cbStatusKomplain;
    private JTextArea txtTanggapan;

    private JTable tblKomplain;
    private DefaultTableModel tableModel;

    private final AkunUser user;

    public FrameKomplain(AkunUser user) {
        this.user = user;
        setTitle("Kostopia - Manajemen Komplain");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        initTopPanels();
        initTablePanel();
        loadPenyewa();
        loadTableData();
    }

    private void initTopPanels() {
        JPanel topPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        JPanel panelAjukan = new JPanel(new GridLayout(4, 2, 6, 6));
        panelAjukan.setBorder(BorderFactory.createTitledBorder("Ajukan Komplain (Penyewa)"));

        cbPenyewa = new JComboBox<>();
        txtJudul = new JTextField();
        txtDeskripsi = new JTextArea(2, 15);
        JButton btnAjukan = new JButton("Kirim Komplain");
        btnAjukan.addActionListener(e -> ajukanKomplain());

        panelAjukan.add(new JLabel("Penyewa:"));
        panelAjukan.add(cbPenyewa);
        panelAjukan.add(new JLabel("Judul Keluhan:"));
        panelAjukan.add(txtJudul);
        panelAjukan.add(new JLabel("Deskripsi:"));
        panelAjukan.add(new JScrollPane(txtDeskripsi));
        panelAjukan.add(new JLabel(""));
        panelAjukan.add(btnAjukan);

        JPanel panelTanggapi = new JPanel(new GridLayout(4, 2, 6, 6));
        panelTanggapi.setBorder(BorderFactory.createTitledBorder("Tanggapi Komplain (Pemilik)"));

        txtIdKomplain = new JTextField();
        txtIdKomplain.setEditable(false);
        cbStatusKomplain = new JComboBox<>(new String[]{"Diajukan", "Diproses", "Selesai"});
        txtTanggapan = new JTextArea(2, 15);
        JButton btnTanggapi = new JButton("Simpan Tanggapan");
        btnTanggapi.addActionListener(e -> tanggapiKomplain());

        panelTanggapi.add(new JLabel("ID Komplain:"));
        panelTanggapi.add(txtIdKomplain);
        panelTanggapi.add(new JLabel("Status Komplain:"));
        panelTanggapi.add(cbStatusKomplain);
        panelTanggapi.add(new JLabel("Tanggapan Pemilik:"));
        panelTanggapi.add(new JScrollPane(txtTanggapan));
        panelTanggapi.add(new JLabel(""));
        panelTanggapi.add(btnTanggapi);

        // Penyewa mengajukan, pemilik menanggapi.
        topPanel.add((user instanceof Penyewa) ? panelAjukan : panelTanggapi);
        add(topPanel, BorderLayout.NORTH);
    }

    private void initTablePanel() {
        String[] cols = {"ID", "Penyewa", "Judul", "Deskripsi", "Tanggal", "Status", "Tanggapan"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblKomplain = new JTable(tableModel);
        tblKomplain.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblKomplain.getSelectedRow();
                if (row >= 0) {
                    txtIdKomplain.setText(tableModel.getValueAt(row, 0).toString());
                    cbStatusKomplain.setSelectedItem(tableModel.getValueAt(row, 5).toString());
                    Object tanggapanObj = tableModel.getValueAt(row, 6);
                    txtTanggapan.setText(tanggapanObj != null ? tanggapanObj.toString() : "");
                }
            }
        });

        JPanel aksi = new JPanel();
        if (user instanceof Penyewa) {
            JButton btnUbah = new JButton("Ubah Komplain Terpilih");
            btnUbah.addActionListener(e -> ubahAtauHapus(false));
            aksi.add(btnUbah);
        }
        JButton btnHapus = new JButton("Hapus Komplain Terpilih");
        btnHapus.addActionListener(e -> ubahAtauHapus(true));
        aksi.add(btnHapus);
        add(aksi, BorderLayout.SOUTH);
        tblKomplain.getSelectionModel().addListSelectionListener(e -> {
            int row = tblKomplain.getSelectedRow();
            if (row >= 0) {
                txtJudul.setText(tableModel.getValueAt(row, 2).toString());
                txtDeskripsi.setText(tableModel.getValueAt(row, 3).toString());
            }
        });

        JScrollPane scrollPane = new JScrollPane(tblKomplain);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        add(scrollPane, BorderLayout.CENTER);
    }

    private void ubahAtauHapus(boolean hapus) {
        int row = tblKomplain.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris komplain pada tabel terlebih dahulu.");
            return;
        }
        int id = (Integer) tableModel.getValueAt(row, 0);
        try {
            if (hapus) {
                if (JOptionPane.showConfirmDialog(this, "Hapus komplain ini?", "Konfirmasi",
                        JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                    return;
                }
                if (!dbKomplain.hapusKomplain(id)) {
                    JOptionPane.showMessageDialog(this, "Komplain yang sudah diproses atau dijawab tidak bisa dihapus.");
                    return;
                }
            } else if (txtJudul.getText().trim().isEmpty() || txtDeskripsi.getText().trim().isEmpty()
                    || !dbKomplain.ubahKomplain(id, txtJudul.getText().trim(), txtDeskripsi.getText().trim())) {
                JOptionPane.showMessageDialog(this, "Isi lengkap; hanya komplain 'Diajukan' yang bisa diubah.");
                return;
            }
            txtJudul.setText("");
            txtDeskripsi.setText("");
            loadTableData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Kesalahan database: " + e.getMessage());
        }
    }

    private void loadPenyewa() {
        try {
            cbPenyewa.removeAllItems();
            for (Penyewa p : dbUser.getAllPenyewa()) {
                if (!(user instanceof Penyewa) || p.getIdUser() == user.getIdUser()) {
                    cbPenyewa.addItem(p);
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat daftar penyewa: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadTableData() {
        try {
            List<Komplain> list = dbKomplain.getAllKomplain();
            tableModel.setRowCount(0);
            for (Komplain k : list) {
                if (user instanceof Penyewa && k.getPenyewa().getIdUser() != user.getIdUser()) {
                    continue;
                }
                tableModel.addRow(new Object[]{
                    k.getIdKomplain(),
                    k.getPenyewa().getNama(),
                    k.getJudul(),
                    k.getDeskripsi(),
                    k.getTanggalKomplain(),
                    k.getStatusKomplain(),
                    k.getTanggapan()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data komplain: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ajukanKomplain() {
        try {
            Penyewa penyewa = (Penyewa) cbPenyewa.getSelectedItem();
            String judul = txtJudul.getText().trim();
            String deskripsi = txtDeskripsi.getText().trim();
            if (penyewa == null || judul.isEmpty() || deskripsi.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Penyewa, judul, dan deskripsi wajib diisi.");
                return;
            }
            Komplain komplain = new Komplain(0, penyewa, judul, deskripsi,
                Date.valueOf(LocalDate.now()), "Diajukan", null);
            dbKomplain.ajukanKomplain(komplain);
            JOptionPane.showMessageDialog(this, "Komplain berhasil dikirim.");
            txtJudul.setText("");
            txtDeskripsi.setText("");
            loadTableData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal mengirim komplain: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tanggapiKomplain() {
        try {
            if (txtIdKomplain.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Pilih baris komplain pada tabel terlebih dahulu.");
                return;
            }
            int id = Integer.parseInt(txtIdKomplain.getText().trim());
            String status = (String) cbStatusKomplain.getSelectedItem();
            String tanggapan = txtTanggapan.getText().trim();

            dbKomplain.tanggapiKomplain(id, status, tanggapan);
            JOptionPane.showMessageDialog(this, "Tanggapan komplain berhasil disimpan.");
            loadTableData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan tanggapan: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
