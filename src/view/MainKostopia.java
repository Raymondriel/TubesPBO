package view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;


public class MainKostopia extends JFrame {

    public MainKostopia() {
        setTitle("Kostopia - Sistem Manajemen Kost");
        setSize(520, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel headerPanel = new JPanel(new GridLayout(2, 1));
        headerPanel.setBackground(new Color(33, 102, 172));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblTitle = new JLabel("KOSTOPIA", SwingConstants.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 26));
        lblTitle.setForeground(Color.WHITE);


        headerPanel.add(lblTitle);
        add(headerPanel, BorderLayout.NORTH);

        JPanel menuPanel = new JPanel(new GridLayout(4, 1, 12, 12));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(25, 60, 25, 60));

        JButton btnKamar = new JButton("1. Manajemen Kamar");
        JButton btnPenyewaan = new JButton("2. Transaksi Penyewaan & Pembayaran");
        JButton btnKomplain = new JButton("3. Manajemen Komplain");
        JButton btnKeluar = new JButton("Keluar");

        Font btnFont = new Font("SansSerif", Font.BOLD, 14);
        btnKamar.setFont(btnFont);
        btnPenyewaan.setFont(btnFont);
        btnKomplain.setFont(btnFont);
        btnKeluar.setFont(btnFont);

        btnKamar.addActionListener(e -> new FrameKamar().setVisible(true));
        btnPenyewaan.addActionListener(e -> JOptionPane.showMessageDialog(this, "Modul Penyewaan & Pembayaran belum diimplementasikan (TODO)."));
        btnKomplain.addActionListener(e -> JOptionPane.showMessageDialog(this, "Modul Manajemen Komplain belum diimplementasikan (TODO)."));
        btnKeluar.addActionListener(e -> System.exit(0));

        menuPanel.add(btnKamar);
        menuPanel.add(btnPenyewaan);
        menuPanel.add(btnKomplain);
        menuPanel.add(btnKeluar);
        add(menuPanel, BorderLayout.CENTER);

       
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new MainKostopia().setVisible(true));
    }
}
