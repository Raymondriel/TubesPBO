package view;

import model.AkunUser;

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
    private final AkunUser currentUser;

    public MainKostopia(AkunUser user) {
        this.currentUser = user;

        setTitle("Kostopia - Sistem Manajemen Kost (" + user.getRole() + ")");
        setSize(520, 440);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel headerPanel = new JPanel(new GridLayout(3, 1));
        headerPanel.setBackground(new Color(33, 102, 172));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel lblTitle = new JLabel("KOSTOPIA", SwingConstants.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 26));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSubtitle = new JLabel("Sistem Manajemen Kost Berbasis Java Swing & MySQL", SwingConstants.CENTER);
        lblSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSubtitle.setForeground(new Color(220, 235, 250));

        JLabel lblUser = new JLabel("Login sebagai: " + user.getNama() + " [" + user.getRole() + "]", SwingConstants.CENTER);
        lblUser.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblUser.setForeground(new Color(255, 240, 170));

        headerPanel.add(lblTitle);
        headerPanel.add(lblSubtitle);
        headerPanel.add(lblUser);
        add(headerPanel, BorderLayout.NORTH);

        JPanel menuPanel = new JPanel(new GridLayout(5, 1, 10, 10));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(20, 60, 20, 60));

        JButton btnKamar = new JButton("1. Manajemen Kamar");
        JButton btnPenyewaan = new JButton("2. Transaksi Penyewaan & Pembayaran");
        JButton btnKomplain = new JButton("3. Manajemen Komplain");
        JButton btnLogout = new JButton("Logout");
        JButton btnKeluar = new JButton("Keluar Aplikasi");

        Font btnFont = new Font("SansSerif", Font.BOLD, 14);
        btnKamar.setFont(btnFont);
        btnPenyewaan.setFont(btnFont);
        btnKomplain.setFont(btnFont);
        btnLogout.setFont(btnFont);
        btnKeluar.setFont(btnFont);

        btnKamar.addActionListener(e -> new FrameKamar(currentUser).setVisible(true));
        btnPenyewaan.addActionListener(e -> new FramePenyewaan(currentUser).setVisible(true));
        btnKomplain.addActionListener(e -> new FrameKomplain(currentUser).setVisible(true));
        btnLogout.addActionListener(e -> prosesLogout());
        btnKeluar.addActionListener(e -> System.exit(0));

        menuPanel.add(btnKamar);
        menuPanel.add(btnPenyewaan);
        menuPanel.add(btnKomplain);
        menuPanel.add(btnLogout);
        menuPanel.add(btnKeluar);
        add(menuPanel, BorderLayout.CENTER);

        JLabel lblFooter = new JLabel("Hak Akses: " + user.getHakAkses(), SwingConstants.CENTER);
        lblFooter.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        lblFooter.setFont(new Font("SansSerif", Font.ITALIC, 10));
        add(lblFooter, BorderLayout.SOUTH);
    }

    private void prosesLogout() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Yakin ingin logout dari akun " + currentUser.getNama() + "?",
            "Konfirmasi Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            new FrameLogin().setVisible(true);
            dispose();
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new FrameLogin().setVisible(true));
    }
}
