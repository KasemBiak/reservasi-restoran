package reservasi.util;

import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalTime;

public class ValidasiTanggal {

    // true kalau tanggal adalah hari ini atau setelahnya (tidak boleh memesan di masa lalu)
    public static boolean bukanTanggalLampau(Date tanggal) {
        if (tanggal == null) return false;
        return !tanggal.toLocalDate().isBefore(LocalDate.now());
    }

    // true kalau tanggal tidak lebih dari 'maksHari' hari ke depan (contoh: 30)
    public static boolean dalamBatasHari(Date tanggal, int maksHari) {
        if (tanggal == null) return false;
        return !tanggal.toLocalDate().isAfter(LocalDate.now().plusDays(maksHari));
    }

    // true kalau format jam valid, contoh "11:00" atau "11:00:00"
    public static boolean jamValid(String jam) {
        if (jam == null) return false;
        try {
            LocalTime.parse(jam.trim());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // true kalau jam selesai lebih akhir dari jam mulai
    public static boolean jamSelesaiSetelahMulai(String mulai, String selesai) {
        try {
            return LocalTime.parse(selesai.trim()).isAfter(LocalTime.parse(mulai.trim()));
        } catch (Exception e) {
            return false;
        }
    }
}