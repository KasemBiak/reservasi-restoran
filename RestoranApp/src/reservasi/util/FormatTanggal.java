package reservasi.util;

import java.sql.Date;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Locale;

public class FormatTanggal {

    private static final String POLA_SQL = "yyyy-MM-dd";
    private static final String POLA_PANJANG = "dd MMMM yyyy";
    private static final String POLA_SINGKAT = "dd/MM/yyyy";
    private static final Locale LOKAL_ID = Locale.forLanguageTag("id-ID");

    public static Date keSql(java.util.Date tanggal) {
        if (tanggal == null) {
            return null;
        }
        return new Date(tanggal.getTime());
    }

    public static Date dariTeks(String teks) {
        if (teks == null || teks.trim().isEmpty()) {
            return null;
        }
        try {
            SimpleDateFormat formatSql = new SimpleDateFormat(POLA_SQL);
            formatSql.setLenient(false);
            java.util.Date parsed = formatSql.parse(teks.trim());
            return new Date(parsed.getTime());
        } catch (ParseException e) {
            return null;
        }
    }

    public static String keTeksPanjang(Date tanggal) {
        if (tanggal == null) {
            return "";
        }
        SimpleDateFormat formatPanjang = new SimpleDateFormat(POLA_PANJANG, LOKAL_ID);
        return formatPanjang.format(new java.util.Date(tanggal.getTime()));
    }

    public static String keTeksSingkat(Date tanggal) {
        if (tanggal == null) {
            return "";
        }
        SimpleDateFormat formatSingkat = new SimpleDateFormat(POLA_SINGKAT);
        return formatSingkat.format(new java.util.Date(tanggal.getTime()));
    }

    public static Date hariIni() {
        return Date.valueOf(LocalDate.now());
    }
}
