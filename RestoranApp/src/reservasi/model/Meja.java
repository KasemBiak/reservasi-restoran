package reservasi.model;

public class Meja {
    private int id;
    private String nomorMeja;
    private int kapasitas;
    private String status; // aktif / nonaktif

    public Meja() {}

    public Meja(int id, String nomorMeja, int kapasitas, String status) {
        this.id = id;
        this.nomorMeja = nomorMeja;
        this.kapasitas = kapasitas;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNomorMeja() { return nomorMeja; }
    public void setNomorMeja(String nomorMeja) { this.nomorMeja = nomorMeja; }

    public int getKapasitas() { return kapasitas; }
    public void setKapasitas(int kapasitas) { this.kapasitas = kapasitas; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() { // tampil di JComboBox
        return nomorMeja + " (" + kapasitas + " kursi)";
    }
}