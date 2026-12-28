package view;

import dao.DbPengeluaran;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.sql.SQLException;

public class FrameLaporan extends JFrame {
    public FrameLaporan() {
        super("Kostopia - Laporan Laba Rugi");
        setSize(650, 360);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Bulan", "Pemasukan", "Pengeluaran", "Laba / Rugi"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        double total = 0;
        try {
            for (Object[] r : new DbPengeluaran().getLaporanLabaRugi()) {
                total += (Double) r[3];
                model.addRow(new Object[]{r[0], rupiah(r[1]), rupiah(r[2]), rupiah(r[3])});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat laporan: " + e.getMessage());
        }
        add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);
        add(new JLabel((total >= 0 ? "Total Laba: " : "Total Rugi: ") + rupiah(Math.abs(total)),
            SwingConstants.CENTER), BorderLayout.SOUTH);
    }

    private static String rupiah(Object angka) {
        return String.format("Rp %,.0f", angka);
    }
}
