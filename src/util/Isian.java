package util;

import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Membaca isian tanggal dan nominal dengan ketat. */
public final class Isian {
    private Isian() {
    }

    /** Menolak tanggal yang tidak ada di kalender, misalnya 2026-02-31. */
    public static Date tanggal(String teks) {
        try {
            return Date.valueOf(LocalDate.parse(teks.trim()));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Tanggal tidak valid: " + teks, e);
        }
    }

    /** Menerima 350000, 350.000, atau 350,000. Titik dan koma adalah pemisah ribuan. */
    public static double nominal(String teks) {
        String nilai = teks.trim().replaceFirst("(?i)^rp", "").replace(" ", "");
        if (nilai.matches("\\d{1,3}(\\.\\d{3})+") || nilai.matches("\\d{1,3}(,\\d{3})+")) {
            nilai = nilai.replace(".", "").replace(",", "");
        }
        if (!nilai.matches("\\d+")) {
            throw new NumberFormatException("Nominal tidak valid: " + teks);
        }
        return Double.parseDouble(nilai);
    }
}
