package view;

import dao.DbUser;
import model.AkunUser;
import model.PemilikKost;
import model.Penyewa;
import exception.KostopiaException;

import javax.swing.JTextField;
import javax.swing.JComboBox;
import javax.swing.JPasswordField;

public class FrameUser extends FrameCrud<AkunUser> {
    private final AkunUser aktif;
    private final JTextField txtNama = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JTextField txtHp = new JTextField();
    private final JComboBox<String> cbRole = new JComboBox<>(new String[]{"Penyewa", "Pemilik"});

    public FrameUser(AkunUser aktif) {
        super("Data User", new DbUser());
        this.aktif = aktif;
        baris("Nama:", txtNama);
        baris("Email:", txtEmail);
        baris("Password (kosong = tetap):", txtPassword);
        baris("No. HP:", txtHp);
        baris("Role (hanya saat tambah):", cbRole);
        susun("ID", "Nama", "Email", "No. HP", "Role");
    }

    @Override
    protected Object[] keBaris(AkunUser u) {
        return new Object[]{u.getIdUser(), u.getNama(), u.getEmail(), u.getNoHp(), u.getRole()};
    }

    @Override
    protected int idDari(AkunUser u) {
        // Akun yang sedang dipakai tidak boleh menghapus dirinya sendiri (id -1 tidak ada).
        return u.getIdUser() == aktif.getIdUser() ? -1 : u.getIdUser();
    }

    @Override
    protected void isiForm(AkunUser u) {
        txtNama.setText(u.getNama());
        txtEmail.setText(u.getEmail());
        txtPassword.setText("");
        txtHp.setText(u.getNoHp());
        cbRole.setSelectedItem(u.getRole());
    }

    @Override
    protected AkunUser bacaForm(AkunUser lama) throws KostopiaException {
        String pw = new String(txtPassword.getPassword()).trim();
        if (lama == null) {
            wajib(pw);
        }
        int id = lama == null ? 0 : lama.getIdUser();
        String role = lama == null ? (String) cbRole.getSelectedItem() : lama.getRole();
        String nama = wajib(txtNama.getText());
        String email = wajib(txtEmail.getText());
        String hp = wajib(txtHp.getText());
        return "Pemilik".equals(role) ? new PemilikKost(id, nama, email, pw, hp) : new Penyewa(id, nama, email, pw, hp);
    }

    @Override
    protected void kosongkan() {
        txtNama.setText("");
        txtEmail.setText("");
        txtPassword.setText("");
        txtHp.setText("");
    }
}
