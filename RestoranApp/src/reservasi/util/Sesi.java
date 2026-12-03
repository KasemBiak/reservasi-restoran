package reservasi.util;

import reservasi.model.User;

public class Sesi {

    public static User penggunaAktif;

    public static boolean sudahLogin() {
        return penggunaAktif != null;
    }

    public static boolean isAdmin() {
        return penggunaAktif != null && "admin".equalsIgnoreCase(penggunaAktif.getRole());
    }

    public static void keluar() {
        penggunaAktif = null;
    }
}
