package model;

import contracts.IPembayaran;
import exception.KostopiaException;
import java.sql.Date;

public class TagihanSewa implements IPembayaran {
    private int idTagihan;
    private int idPemesanan;
    private Date tanggalTagihan;
    private Date jatuhTempo;
    private double totalTagihan;
    private String statusTagihan;

    public TagihanSewa() {
    }

    public TagihanSewa(int idTagihan, int idPemesanan, Date tanggalTagihan,
                       Date jatuhTempo, double totalTagihan, String statusTagihan) {
        this.idTagihan = idTagihan;
        this.idPemesanan = idPemesanan;
        this.tanggalTagihan = tanggalTagihan;
        this.jatuhTempo = jatuhTempo;
        this.totalTagihan = totalTagihan;
        this.statusTagihan = statusTagihan;
    }

    public int getIdTagihan() {
        return idTagihan;
    }

    public void setIdTagihan(int idTagihan) {
        this.idTagihan = idTagihan;
    }

    public int getIdPemesanan() {
        return idPemesanan;
    }

    public void setIdPemesanan(int idPemesanan) {
        this.idPemesanan = idPemesanan;
    }

    public Date getTanggalTagihan() {
        return tanggalTagihan;
    }

    public void setTanggalTagihan(Date tanggalTagihan) {
        this.tanggalTagihan = tanggalTagihan;
    }

    public Date getJatuhTempo() {
        return jatuhTempo;
    }

    public void setJatuhTempo(Date jatuhTempo) {
        this.jatuhTempo = jatuhTempo;
    }

    public double getTotalTagihan() {
        return totalTagihan;
    }

    public void setTotalTagihan(double totalTagihan) {
        this.totalTagihan = totalTagihan;
    }

    public String getStatusTagihan() {
        return statusTagihan;
    }

    public void setStatusTagihan(String statusTagihan) {
        this.statusTagihan = statusTagihan;
    }

    @Override
    public double hitungTotalBayar() {
        return this.totalTagihan;
    }

    @Override
    public void prosesTransaksi(double nominalDibayar) throws KostopiaException {
        if ("Lunas".equalsIgnoreCase(this.statusTagihan)) {
            throw new KostopiaException("Tagihan ini sudah berstatus Lunas.");
        }
        if (nominalDibayar < this.totalTagihan) {
            throw new KostopiaException(
                String.format("Nominal pembayaran (Rp %,.0f) kurang dari total tagihan (Rp %,.0f).",
                    nominalDibayar, this.totalTagihan)
            );
        }
        if (nominalDibayar > this.totalTagihan) {
            throw new KostopiaException("Nominal pembayaran melebihi total tagihan.");
        }
        this.statusTagihan = "Lunas";
    }
}
