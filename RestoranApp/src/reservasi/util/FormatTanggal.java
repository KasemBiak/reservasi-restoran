package reservasi.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class FormatTanggal {

    private static final Locale INDONESIA = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter FORMAT_PANJANG =
            DateTimeFormatter.ofPattern("d MMMM yyyy", INDONESIA);

    // java.util.Date (misalnya dari JSpinner) -> java.sql.Date untuk disimpan ke database
    public static java.sql.Date keSql(java.util.Date tanggal) {
        return new java.sql.Date(tanggal.getTime());
    }

    // Teks "2026-11-28" -> java.sql.Date. Mengembalikan null kalau formatnya salah
    public static java.sql.Date dariTeks(String teks) {
        try {
            return java.sql.Date.valueOf(LocalDate.parse(teks.trim()));
        } catch (Exception e) {
            return null;
        }
    }

    // java.sql.Date -> "28 November 2026" (untuk ditampilkan di tabel/label)
    public static String keTeksPanjang(java.sql.Date tanggal) {
        if (tanggal == null) return "-";
        return tanggal.toLocalDate().format(FORMAT_PANJANG);
    }

    // java.sql.Date -> "2026-11-28"
    public static String keTeksSingkat(java.sql.Date tanggal) {
        return tanggal == null ? "-" : tanggal.toString();
    }

    // Tanggal hari ini sebagai java.sql.Date
    public static java.sql.Date hariIni() {
        return java.sql.Date.valueOf(LocalDate.now());
    }
}