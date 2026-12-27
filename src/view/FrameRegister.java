package view;

import dao.DbUser;
import exception.KostopiaException;
import model.AkunUser;
import model.PemilikKost;
import model.Penyewa;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.SQLException;

public class FrameRegister extends JFrame {
    private final DbUser dbUser = new DbUser();
    private final JFrame parentFrame;

    private JTextField txtNama;
    private JTextField txtEmail;
    private JPasswordField txtPassword;
    private JTextField txtNoHp;
    private JComboBox<String> cbRole;

    public FrameRegister(JFrame parentFrame) {
        this.parentFrame = parentFrame;
        setTitle("Kostopia - Daftar Akun Baru");
        setSize(400, 320);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(parentFrame);
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridLayout(6, 2, 8, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        txtNama = new JTextField();
        txtEmail = new JTextField();
        txtPassword = new JPasswordField();
        txtNoHp = new JTextField();
        cbRole = new JComboBox<>(new String[]{"Penyewa", "Pemilik"});

        JButton btnDaftar = new JButton("Daftar");
        JButton btnBatal = new JButton("Batal");

        btnDaftar.addActionListener(e -> prosesDaftar());
        btnBatal.addActionListener(e -> dispose());

        formPanel.add(new JLabel("Nama Lengkap:"));
        formPanel.add(txtNama);
        formPanel.add(new JLabel("Email:"));
        formPanel.add(txtEmail);
        formPanel.add(new JLabel("Password:"));
        formPanel.add(txtPassword);
        formPanel.add(new JLabel("No. HP:"));
        formPanel.add(txtNoHp);
        formPanel.add(new JLabel("Role:"));
        formPanel.add(cbRole);
        formPanel.add(btnBatal);
        formPanel.add(btnDaftar);

        add(formPanel, BorderLayout.CENTER);
    }

    private void prosesDaftar() {
        String nama = txtNama.getText().trim();
        String email = txtEmail.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String noHp = txtNoHp.getText().trim();
        String role = (String) cbRole.getSelectedItem();

        if (nama.isEmpty() || email.isEmpty() || password.isEmpty() || noHp.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        AkunUser user;
        if ("Pemilik".equalsIgnoreCase(role)) {
            user = new PemilikKost(0, nama, email, password, noHp);
        } else {
            user = new Penyewa(0, nama, email, password, noHp);
        }

        try {
            dbUser.register(user);
            JOptionPane.showMessageDialog(this, "Pendaftaran berhasil! Silakan login dengan akun Anda.");
            dispose();
        } catch (KostopiaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Registrasi Gagal", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Kesalahan database: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
