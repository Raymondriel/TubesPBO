package model;

import java.util.EnumSet;
import java.util.Set;

public enum FasilitasTambahan {
    AC("AC", 150000, true),
    WIFI("WiFi", 50000, true),
    WATER_HEATER("Water Heater", 75000, false),
    TV("TV", 100000, true),
    BALKON("Balkon", 50000, false);

    private final String nama;
    private final double hargaBulanan;
    private final boolean termasukVip;

    FasilitasTambahan(String nama, double hargaBulanan, boolean termasukVip) {
        this.nama = nama;
        this.hargaBulanan = hargaBulanan;
        this.termasukVip = termasukVip;
    }

    public String getNama() {
        return nama;
    }

    public double getHargaBulanan() {
        return hargaBulanan;
    }

    public boolean isTermasukVip() {
        return termasukVip;
    }

    public static Set<FasilitasTambahan> dariDaftar(String daftar) {
        Set<FasilitasTambahan> terpilih = EnumSet.noneOf(FasilitasTambahan.class);
        if (daftar == null || daftar.trim().isEmpty()) {
            return terpilih;
        }

        for (String item : daftar.split(",")) {
            for (FasilitasTambahan fasilitas : values()) {
                if (fasilitas.nama.equalsIgnoreCase(item.trim())) {
                    terpilih.add(fasilitas);
                }
            }
        }
        return terpilih;
    }

    public static String keDaftar(Set<FasilitasTambahan> terpilih) {
        StringBuilder daftar = new StringBuilder();
        for (FasilitasTambahan fasilitas : values()) {
            if (terpilih.contains(fasilitas)) {
                if (daftar.length() > 0) {
                    daftar.append(", ");
                }
                daftar.append(fasilitas.nama);
            }
        }
        return daftar.toString();
    }

    public static double hitungBiayaBulanan(String daftar) {
        return hitungBiayaBulanan(daftar, false);
    }

    public static double hitungBiayaBulanan(String daftar, boolean vip) {
        double total = 0;
        for (FasilitasTambahan fasilitas : dariDaftar(daftar)) {
            if (!vip || !fasilitas.termasukVip) {
                total += fasilitas.hargaBulanan;
            }
        }
        return total;
    }

}
