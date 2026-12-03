package reservasi.util;

import java.text.NumberFormat;
import java.util.Locale;

public class FormatRupiah {

    private static final Locale LOKAL_ID = Locale.forLanguageTag("id-ID");

    public static String keRupiah(int angka) {
        NumberFormat formatId = NumberFormat.getCurrencyInstance(LOKAL_ID);
        formatId.setMaximumFractionDigits(0);
        String hasil = formatId.format(angka);
        // Pastikan ada spasi setelah "Rp" agar konsisten menjadi "Rp 25.000"
        return hasil.replace("Rp", "Rp ").replaceAll("\\s+", " ").trim();
    }

    public static int keAngka(String teks) {
        if (teks == null || teks.trim().isEmpty()) {
            return -1;
        }
        // Ambil hanya digit angka agar input "Rp 25.000" atau "25000" bisa diproses
        String angkaSaja = teks.replaceAll("[^0-9]", "");
        if (angkaSaja.isEmpty()) {
            return -1;
        }
        try {
            return Integer.parseInt(angkaSaja);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
