package contracts;

import exception.KostopiaException;

public interface IPembayaran {
    double hitungTotalBayar();
    void prosesTransaksi(double nominalDibayar) throws KostopiaException;
}
