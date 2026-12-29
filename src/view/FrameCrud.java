package view;

import contracts.ICrud;
import exception.KostopiaException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Kerangka layar CRUD: form di atas, tabel di bawah. Detail diisi subclass. */
public abstract class FrameCrud<T> extends JFrame {
    private final ICrud<T> dao;
    private final List<T> data = new ArrayList<>();
    private final JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
    private DefaultTableModel model;
    private JTable tabel;

    protected FrameCrud(String judul, ICrud<T> dao) {
        super("Kostopia - " + judul);
        this.dao = dao;
    }

    /** Dipanggil di akhir konstruktor subclass, setelah komponen form dibuat. */
    protected final void susun(String... kolom) {
        setSize(850, 560);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        model = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabel = new JTable(model);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            int row = tabel.getSelectedRow();
            if (row >= 0) {
                isiForm(data.get(row));
            }
        });
        JPanel tombol = new JPanel();
        if (bisaTambah()) {
            tambahTombol(tombol, "Tambah", () -> {
                dao.tambah(bacaForm(null));
                selesai();
            });
        }
        JButton btnUbah = new JButton("Ubah");
        pasangTombol(tombol, btnUbah, () -> {
            T t = terpilih();
            if (!sebelumUbah(btnUbah)) {
                return;
            }
            dao.ubah(bacaForm(t));
            selesai();
        });
        tambahTombol(tombol, "Hapus", () -> {
            T t = terpilih();
            if (JOptionPane.showConfirmDialog(this, "Hapus data terpilih?", "Konfirmasi",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                dao.hapus(idDari(t));
                selesai();
            }
        });
        tambahTombol(tombol, "Reset", this::selesai);
        tombolTambahan(tombol);

        JPanel atas = new JPanel(new BorderLayout());
        atas.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        atas.add(form, BorderLayout.CENTER);
        atas.add(tombol, BorderLayout.SOUTH);
        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        aturTabel(tabel);
        muat();
    }

    protected final void baris(String label, JComponent input) {
        form.add(new JLabel(label));
        form.add(input);
    }

    private interface Aksi {
        void jalankan() throws SQLException, KostopiaException;
    }

    private void tambahTombol(JPanel panel, String teks, Aksi aksi) {
        pasangTombol(panel, new JButton(teks), aksi);
    }

    private void pasangTombol(JPanel panel, JButton b, Aksi aksi) {
        b.addActionListener(e -> {
            try {
                aksi.jalankan();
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

    protected final T terpilih() throws KostopiaException {
        int row = tabel.getSelectedRow();
        if (row < 0) {
            throw new KostopiaException("Pilih baris pada tabel terlebih dahulu.");
        }
        return data.get(row);
    }

    protected final String wajib(String nilai) throws KostopiaException {
        if (nilai.trim().isEmpty()) {
            throw new KostopiaException("Isian wajib belum lengkap.");
        }
        return nilai.trim();
    }

    protected final void selesai() {
        muat();
        kosongkan();
    }

    private void muat() {
        try {
            List<T> baru = dao.getAll();
            tabel.clearSelection();
            data.clear();
            data.addAll(baru);
            model.setRowCount(0);
            for (T t : data) {
                model.addRow(keBaris(t));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data: " + e.getMessage());
        }
    }

    protected void tombolTambahan(JPanel panel) {
    }

    /** Subclass mengembalikan false bila data tidak boleh ditambah dari layar ini. */
    protected boolean bisaTambah() {
        return true;
    }

    /** Kembalikan false untuk menunda penyimpanan, misalnya saat form baru dibuka untuk diedit. */
    protected boolean sebelumUbah(JButton tombol) {
        return true;
    }

    protected void aturTabel(JTable tabel) {
    }

    protected abstract Object[] keBaris(T t);

    protected abstract int idDari(T t);

    protected abstract void isiForm(T t);

    /** lama == null berarti data baru. */
    protected abstract T bacaForm(T lama) throws KostopiaException;

    protected abstract void kosongkan();
}
