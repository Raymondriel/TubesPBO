package model;

import exception.KostopiaException;
import java.sql.Date;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Penyewaan {
    private int idPemesanan;
    private Penyewa penyewa;
    private KamarBase kamar;
    private Date tanggalPesan;
    private Date tanggalMulai;
    private Date tanggalSelesai;
    private String statusPemesanan;
    private TagihanSewa tagihan;

    public Penyewaan() {
    }

    public Penyewaan(int idPemesanan, Penyewa penyewa, KamarBase kamar,
                     Date tanggalPesan, Date tanggalMulai, Date tanggalSelesai,
                     String statusPemesanan) throws KostopiaException {
        if (kamar == null) {
            throw new KostopiaException("Kamar harus dipilih.");
        }
        if (!"Tersedia".equalsIgnoreCase(kamar.getStatusKamar())) {
            throw new KostopiaException("Kamar " + kamar.getNomorKamar() + " tidak tersedia (status: " + kamar.getStatusKamar() + ").");
        }
        if (tanggalMulai == null || tanggalSelesai == null) {
            throw new KostopiaException("Tanggal mulai dan tanggal selesai harus diisi.");
        }

        LocalDate mulai = tanggalMulai.toLocalDate();
        LocalDate selesai = tanggalSelesai.toLocalDate();
        long bulan = ChronoUnit.MONTHS.between(mulai, selesai);
        if (bulan < 1) {
            throw new KostopiaException("Durasi sewa minimal adalah 1 bulan.");
        }

        this.idPemesanan = idPemesanan;
        this.penyewa = penyewa;
        this.kamar = kamar;
        this.tanggalPesan = tanggalPesan;
        this.tanggalMulai = tanggalMulai;
        this.tanggalSelesai = tanggalSelesai;
        this.statusPemesanan = statusPemesanan;

        double totalBiaya = kamar.hitungBiayaBulanan() * bulan;
        Date jatuhTempo = Date.valueOf(mulai.plusDays(5));
        this.tagihan = new TagihanSewa(0, idPemesanan, tanggalPesan, jatuhTempo, totalBiaya, "Belum Lunas");
    }

    public int getIdPemesanan() {
        return idPemesanan;
    }

    public void setIdPemesanan(int idPemesanan) {
        this.idPemesanan = idPemesanan;
        if (this.tagihan != null) {
            this.tagihan.setIdPemesanan(idPemesanan);
        }
    }

    public Penyewa getPenyewa() {
        return penyewa;
    }

    public void setPenyewa(Penyewa penyewa) {
        this.penyewa = penyewa;
    }

    public KamarBase getKamar() {
        return kamar;
    }

    public void setKamar(KamarBase kamar) {
        this.kamar = kamar;
    }

    public Date getTanggalPesan() {
        return tanggalPesan;
    }

    public void setTanggalPesan(Date tanggalPesan) {
        this.tanggalPesan = tanggalPesan;
    }

    public Date getTanggalMulai() {
        return tanggalMulai;
    }

    public void setTanggalMulai(Date tanggalMulai) {
        this.tanggalMulai = tanggalMulai;
    }

    public Date getTanggalSelesai() {
        return tanggalSelesai;
    }

    public void setTanggalSelesai(Date tanggalSelesai) {
        this.tanggalSelesai = tanggalSelesai;
    }

    public String getStatusPemesanan() {
        return statusPemesanan;
    }

    public void setStatusPemesanan(String statusPemesanan) {
        this.statusPemesanan = statusPemesanan;
    }

    public TagihanSewa getTagihan() {
        return tagihan;
    }

    public void setTagihan(TagihanSewa tagihan) {
        this.tagihan = tagihan;
    }

    public static long hitungDurasiBulan(LocalDate mulai, LocalDate selesai) throws KostopiaException {
        if (mulai == null || selesai == null) {
            throw new KostopiaException("Tanggal mulai dan tanggal selesai harus diisi.");
        }
        long bulan = ChronoUnit.MONTHS.between(mulai, selesai);
        if (bulan < 1) {
            throw new KostopiaException("Durasi sewa minimal adalah 1 bulan.");
        }
        return bulan;
    }
}
