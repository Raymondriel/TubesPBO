package model;

public class KamarVIP extends KamarBase {
    public static final double HARGA_DASAR = 1500000.0;
    public static final String FASILITAS_DASAR = "Kasur queen, AC, WiFi, kamar mandi dalam, TV";

    public KamarVIP() {
        this(0, null, null, "", "", "");
    }

    public KamarVIP(int idKamar, PemilikKost pemilik, KategoriKamar kategori,
                    String nomorKamar, String statusKamar, String fasilitas) {
        super(idKamar, pemilik, kategori, nomorKamar, statusKamar, HARGA_DASAR, fasilitas);
    }

    @Override
    public double hitungBiayaBulanan() {
        return HARGA_DASAR + FasilitasTambahan.hitungBiayaBulanan(getFasilitas(), true);
    }

    @Override
    public String getFasilitasDasar() {
        return FASILITAS_DASAR;
    }
}
