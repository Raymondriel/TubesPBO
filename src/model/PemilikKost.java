package model;

public class PemilikKost extends AkunUser {

    public PemilikKost() {
        super();
    }

    public PemilikKost(int idUser, String nama, String email, String password, String noHp) {
        super(idUser, nama, email, password, noHp);
    }

    @Override
    public String getRole() {
        return "Pemilik";
    }

    @Override
    public String getHakAkses() {
        return "KELOLA_KAMAR, KELOLA_SEWA, TANGGAPI_KOMPLAIN, KELOLA_PEMBAYARAN, KELOLA_PENGELUARAN, LIHAT_LAPORAN";
    }
}
