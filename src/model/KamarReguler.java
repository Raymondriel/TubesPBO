package model;

public class KamarReguler extends KamarBase {
    public KamarReguler() {
        super();
    }

    public KamarReguler(int idKamar, PemilikKost pemilik, KategoriKamar kategori,
                        String nomorKamar, String statusKamar, double harga, String fasilitas) {
        super(idKamar, pemilik, kategori, nomorKamar, statusKamar, harga, fasilitas);
    }

    @Override
    public double hitungBiayaBulanan() {
        return this.harga;
    }
}
