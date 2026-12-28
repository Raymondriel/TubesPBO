package model;

public class KamarReguler extends KamarBase {
    public static final double HARGA_DASAR = 850000.0;
    public static final String FASILITAS_DASAR = "Kasur single, lemari, meja, kipas angin";

    public KamarReguler() {
        this(0, null, null, "", "", "");
    }

    public KamarReguler(int idKamar, PemilikKost pemilik, KategoriKamar kategori,
                        String nomorKamar, String statusKamar, String fasilitas) {
        super(idKamar, pemilik, kategori, nomorKamar, statusKamar, HARGA_DASAR, fasilitas);
    }

    @Override
    public double hitungBiayaBulanan() {
        return HARGA_DASAR + FasilitasTambahan.hitungBiayaBulanan(getFasilitas());
    }

    @Override
    public String getFasilitasDasar() {
        return FASILITAS_DASAR;
    }
}
