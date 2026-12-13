package model;

public class Penyewa extends AkunUser {

    public Penyewa() {
        super();
    }

    public Penyewa(int idUser, String nama, String email, String password, String noHp) {
        super(idUser, nama, email, password, noHp);
    }

    @Override
    public String getRole() {
        return "Penyewa";
    }

    @Override
    public String getHakAkses() {
        return "SEWA_KAMAR, BAYAR_TAGIHAN, AJUKAN_KOMPLAIN";
    }
}
