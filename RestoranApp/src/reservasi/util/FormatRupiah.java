package reservasi.util;

import java.text.NumberFormat;
import java.util.Locale;

public class FormatRupiah {

    private static final NumberFormat FORMAT =
            NumberFormat.getInstance(Locale.forLanguageTag("id-ID"));

    // 25000 -> "Rp 25.000"
    public static String keRupiah(int angka) {
        return "Rp " + FORMAT.format(angka);
    }

    // "Rp 25.000" atau "25000" -> 25000. Mengembalikan -1 kalau tidak valid
    public static int keAngka(String teks) {
        try {
            return Integer.parseInt(teks.replaceAll("[^0-9]", ""));
        } catch (Exception e) {
            return -1;
        }
    }
}