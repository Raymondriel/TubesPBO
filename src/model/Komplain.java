package model;

import java.sql.Date;

public class Komplain {
    private int idKomplain;
    private Penyewa penyewa;
    private String judul;
    private String deskripsi;
    private Date tanggalKomplain;
    private String statusKomplain; // 'Diajukan', 'Diproses', 'Selesai'
    private String tanggapan;

    public Komplain() {
    }

    public Komplain(int idKomplain, Penyewa penyewa, String judul, String deskripsi,
                    Date tanggalKomplain, String statusKomplain, String tanggapan) {
        this.idKomplain = idKomplain;
        this.penyewa = penyewa;
        this.judul = judul;
        this.deskripsi = deskripsi;
        this.tanggalKomplain = tanggalKomplain;
        this.statusKomplain = statusKomplain;
        this.tanggapan = tanggapan;
    }

    public int getIdKomplain() {
        return idKomplain;
    }

    public void setIdKomplain(int idKomplain) {
        this.idKomplain = idKomplain;
    }

    public Penyewa getPenyewa() {
        return penyewa;
    }

    public void setPenyewa(Penyewa penyewa) {
        this.penyewa = penyewa;
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = judul;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public Date getTanggalKomplain() {
        return tanggalKomplain;
    }

    public void setTanggalKomplain(Date tanggalKomplain) {
        this.tanggalKomplain = tanggalKomplain;
    }

    public String getStatusKomplain() {
        return statusKomplain;
    }

    public void setStatusKomplain(String statusKomplain) {
        this.statusKomplain = statusKomplain;
    }

    public String getTanggapan() {
        return tanggapan;
    }

    public void setTanggapan(String tanggapan) {
        this.tanggapan = tanggapan;
    }
}
