package reservasi.util;

import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

public class ValidasiTanggal {

    public static boolean bukanTanggalLampau(Date tanggal) {
        if (tanggal == null) {
            return false;
        }
        LocalDate input = tanggal.toLocalDate();
        LocalDate hariIni = LocalDate.now();
        return !input.isBefore(hariIni);
    }

    public static boolean dalamBatasHari(Date tanggal, int maksimalHari) {
        if (tanggal == null || maksimalHari < 0) {
            return false;
        }
        LocalDate input = tanggal.toLocalDate();
        LocalDate hariIni = LocalDate.now();
        long selisihHari = ChronoUnit.DAYS.between(hariIni, input);
        return selisihHari >= 0 && selisihHari <= maksimalHari;
    }

    public static boolean jamValid(String jam) {
        if (jam == null || jam.trim().isEmpty()) {
            return false;
        }
        try {
            parseJam(jam.trim());
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    public static boolean jamSelesaiSetelahMulai(String jamMulai, String jamSelesai) {
        if (!jamValid(jamMulai) || !jamValid(jamSelesai)) {
            return false;
        }
        LocalTime mulai = parseJam(jamMulai.trim());
        LocalTime selesai = parseJam(jamSelesai.trim());
        return selesai.isAfter(mulai);
    }

    private static LocalTime parseJam(String jam) {
        return LocalTime.parse(jam, tentukanFormatter(jam));
    }

    private static DateTimeFormatter tentukanFormatter(String jam) {
        long jumlahTitikDua = jam.chars().filter(ch -> ch == ':').count();
        if (jumlahTitikDua == 1) {
            return DateTimeFormatter.ofPattern("H:mm");
        }
        return DateTimeFormatter.ofPattern("H:mm:ss");
    }
}
