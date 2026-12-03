package reservasi.model;

import java.sql.Date;

public class Reservasi {

    private int id;
    private int userId;
    private int mejaId;
    private int slotId;
    private Date tanggal;
    private String status;
    private int totalHarga;

    // Field tambahan hasil JOIN untuk kebutuhan tampilan tabel/rekap
    private String namaPelanggan;
    private String nomorMeja;
    private String namaSesi;

    public Reservasi() {
    }

    public Reservasi(int userId, int mejaId, int slotId, Date tanggal) {
        this.userId = userId;
        this.mejaId = mejaId;
        this.slotId = slotId;
        this.tanggal = tanggal;
        this.status = "aktif";
    }

    public Reservasi(int id, int userId, int mejaId, int slotId, Date tanggal, String status, int totalHarga) {
        this.id = id;
        this.userId = userId;
        this.mejaId = mejaId;
        this.slotId = slotId;
        this.tanggal = tanggal;
        this.status = status;
        this.totalHarga = totalHarga;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getMejaId() {
        return mejaId;
    }

    public void setMejaId(int mejaId) {
        this.mejaId = mejaId;
    }

    public int getSlotId() {
        return slotId;
    }

    public void setSlotId(int slotId) {
        this.slotId = slotId;
    }

    public Date getTanggal() {
        return tanggal;
    }

    public void setTanggal(Date tanggal) {
        this.tanggal = tanggal;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getTotalHarga() {
        return totalHarga;
    }

    public void setTotalHarga(int totalHarga) {
        this.totalHarga = totalHarga;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public void setNamaPelanggan(String namaPelanggan) {
        this.namaPelanggan = namaPelanggan;
    }

    public String getNomorMeja() {
        return nomorMeja;
    }

    public void setNomorMeja(String nomorMeja) {
        this.nomorMeja = nomorMeja;
    }

    public String getNamaSesi() {
        return namaSesi;
    }

    public void setNamaSesi(String namaSesi) {
        this.namaSesi = namaSesi;
    }
}
