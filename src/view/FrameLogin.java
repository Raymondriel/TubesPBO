package view;

import dao.DbUser;
import exception.KostopiaException;
import model.AkunUser;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;

public class FrameLogin extends JFrame {
    private final DbUser dbUser = new DbUser();
    private JTextField txtEmail;
    private JPasswordField txtPassword;

    public FrameLogin() {
        setTitle("Kostopia - Login");
        setSize(420, 310);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel headerPanel = new JPanel(new GridLayout(2, 1));
        headerPanel.setBackground(new Color(33, 102, 172));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblTitle = new JLabel("KOSTOPIA", SwingConstants.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Silakan Login untuk Melanjutkan", SwingConstants.CENTER);
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setForeground(new Color(220, 235, 250));

        headerPanel.add(lblTitle);
        headerPanel.add(lblSub);
        add(headerPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 8, 12));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));

        txtEmail = new JTextField();
        txtPassword = new JPasswordField();

        formPanel.add(new JLabel("Email:"));
        formPanel.add(txtEmail);
        formPanel.add(new JLabel("Password:"));
        formPanel.add(txtPassword);

        JButton btnLogin = new JButton("Login");
        JButton btnRegister = new JButton("Daftar Akun");
        btnLogin.setFont(new Font("SansSerif", Font.BOLD, 13));

        btnLogin.addActionListener(e -> prosesLogin());
        btnRegister.addActionListener(e -> new FrameRegister(this).setVisible(true));
        txtPassword.addActionListener(e -> prosesLogin());

        formPanel.add(btnRegister);
        formPanel.add(btnLogin);

        add(formPanel, BorderLayout.CENTER);

        JLabel lblHint = new JLabel("Demo: budi@kostopia.com / pemilik123  |  ani@gmail.com / penyewa123", SwingConstants.CENTER);
        lblHint.setFont(new Font("SansSerif", Font.ITALIC, 10));
        lblHint.setBorder(BorderFactory.createEmptyBorder(0, 5, 10, 5));
        add(lblHint, BorderLayout.SOUTH);
    }

    private void prosesLogin() {
        String email = txtEmail.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Email dan password wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            AkunUser user = dbUser.login(email, password);
            JOptionPane.showMessageDialog(this,
                "Selamat datang, " + user.getNama() + " (" + user.getRole() + ")!");
            new MainKostopia(user).setVisible(true);
            dispose();
        } catch (KostopiaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Login Gagal", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Kesalahan database: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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
