package model;

import java.sql.Date;

public class Pengeluaran {
    private int idPengeluaran;
    private int idUser;
    private Integer idKamar;
    private String kategori;
    private Date tanggal;
    private double jumlah;
    private String keterangan;

    public Pengeluaran() {
    }

    public Pengeluaran(int idPengeluaran, int idUser, Integer idKamar,
                       String kategori, Date tanggal, double jumlah, String keterangan) {
        this.idPengeluaran = idPengeluaran;
        this.idUser = idUser;
        this.idKamar = idKamar;
        this.kategori = kategori;
        this.tanggal = tanggal;
        this.jumlah = jumlah;
        this.keterangan = keterangan;
    }

    public int getIdPengeluaran() {
        return idPengeluaran;
    }

    public void setIdPengeluaran(int idPengeluaran) {
        this.idPengeluaran = idPengeluaran;
    }

    public int getIdUser() {
        return idUser;
    }

    public void setIdUser(int idUser) {
        this.idUser = idUser;
    }

    public Integer getIdKamar() {
        return idKamar;
    }

    public void setIdKamar(Integer idKamar) {
        this.idKamar = idKamar;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public Date getTanggal() {
        return tanggal;
    }

    public void setTanggal(Date tanggal) {
        this.tanggal = tanggal;
    }

    public double getJumlah() {
        return jumlah;
    }

    public void setJumlah(double jumlah) {
        this.jumlah = jumlah;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }
}
