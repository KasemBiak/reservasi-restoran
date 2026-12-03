package reservasi.model;

public class Waktu {

    private int id;
    private String namaSesi;
    private String jamMulai;
    private String jamSelesai;
    private int biaya;

    public Waktu() {
    }

    public Waktu(String namaSesi, String jamMulai, String jamSelesai, int biaya) {
        this.namaSesi = namaSesi;
        this.jamMulai = jamMulai;
        this.jamSelesai = jamSelesai;
        this.biaya = biaya;
    }

    public Waktu(int id, String namaSesi, String jamMulai, String jamSelesai, int biaya) {
        this.id = id;
        this.namaSesi = namaSesi;
        this.jamMulai = jamMulai;
        this.jamSelesai = jamSelesai;
        this.biaya = biaya;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNamaSesi() {
        return namaSesi;
    }

    public void setNamaSesi(String namaSesi) {
        this.namaSesi = namaSesi;
    }

    public String getJamMulai() {
        return jamMulai;
    }

    public void setJamMulai(String jamMulai) {
        this.jamMulai = jamMulai;
    }

    public String getJamSelesai() {
        return jamSelesai;
    }

    public void setJamSelesai(String jamSelesai) {
        this.jamSelesai = jamSelesai;
    }

    public int getBiaya() {
        return biaya;
    }

    public void setBiaya(int biaya) {
        this.biaya = biaya;
    }

    @Override
    public String toString() {
        String mulaiSingkat = (jamMulai != null && jamMulai.length() >= 5) ? jamMulai.substring(0, 5) : jamMulai;
        String selesaiSingkat = (jamSelesai != null && jamSelesai.length() >= 5) ? jamSelesai.substring(0, 5) : jamSelesai;
        return namaSesi + " (" + mulaiSingkat + " - " + selesaiSingkat + ")";
    }
}
