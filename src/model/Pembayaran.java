package model;

import java.sql.Date;

public class Pembayaran {
    private int idPembayaran;
    private int idTagihan;
    private Date tanggalBayar;
    private double jumlahBayar;
    private String metodePembayaran;
    private String buktiPembayaran;

    public Pembayaran() {
    }

    public Pembayaran(int idPembayaran, int idTagihan, Date tanggalBayar,
                      double jumlahBayar, String metodePembayaran, String buktiPembayaran) {
        this.idPembayaran = idPembayaran;
        this.idTagihan = idTagihan;
        this.tanggalBayar = tanggalBayar;
        this.jumlahBayar = jumlahBayar;
        this.metodePembayaran = metodePembayaran;
        this.buktiPembayaran = buktiPembayaran;
    }

    public int getIdPembayaran() {
        return idPembayaran;
    }

    public void setIdPembayaran(int idPembayaran) {
        this.idPembayaran = idPembayaran;
    }

    public int getIdTagihan() {
        return idTagihan;
    }

    public void setIdTagihan(int idTagihan) {
        this.idTagihan = idTagihan;
    }

    public Date getTanggalBayar() {
        return tanggalBayar;
    }

    public void setTanggalBayar(Date tanggalBayar) {
        this.tanggalBayar = tanggalBayar;
    }

    public double getJumlahBayar() {
        return jumlahBayar;
    }

    public void setJumlahBayar(double jumlahBayar) {
        this.jumlahBayar = jumlahBayar;
    }

    public String getMetodePembayaran() {
        return metodePembayaran;
    }

    public void setMetodePembayaran(String metodePembayaran) {
        this.metodePembayaran = metodePembayaran;
    }

    public String getBuktiPembayaran() {
        return buktiPembayaran;
    }

    public void setBuktiPembayaran(String buktiPembayaran) {
        this.buktiPembayaran = buktiPembayaran;
    }
}
