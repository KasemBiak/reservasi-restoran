package reservasi;

public class Main {
    
    public static void main(String[] args) {
    if (reservasi.config.Koneksi.getConnection() != null) {
        System.out.println("Koneksi berhasil");
    } else {
        System.out.println("Koneksi gagal");
    }
}
    
}
    
