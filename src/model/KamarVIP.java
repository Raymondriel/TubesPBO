package model;

public class KamarVIP extends KamarBase {
    public static final double BIAYA_MAINTENANCE_AC_WIFI = 150000.0;

    public KamarVIP() {
        super();
    }

    public KamarVIP(int idKamar, PemilikKost pemilik, KategoriKamar kategori,
                    String nomorKamar, String statusKamar, double harga, String fasilitas) {
        super(idKamar, pemilik, kategori, nomorKamar, statusKamar, harga, fasilitas);
    }

    @Override
    public double hitungBiayaBulanan() {
        return this.harga + BIAYA_MAINTENANCE_AC_WIFI;
    }
}
