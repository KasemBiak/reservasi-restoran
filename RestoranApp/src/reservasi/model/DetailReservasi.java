package reservasi.model;

public class DetailReservasi {

    private int id;
    private int reservasiId;
    private int menuId;
    private int jumlah;
    private int subtotal;

    // Field tambahan hasil JOIN dengan tabel menu
    private String namaMenu;
    private int hargaSatuan;

    public DetailReservasi() {
    }

    public DetailReservasi(int menuId, int jumlah) {
        this.menuId = menuId;
        this.jumlah = jumlah;
    }

    public DetailReservasi(int id, int reservasiId, int menuId, int jumlah, int subtotal) {
        this.id = id;
        this.reservasiId = reservasiId;
        this.menuId = menuId;
        this.jumlah = jumlah;
        this.subtotal = subtotal;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getReservasiId() {
        return reservasiId;
    }

    public void setReservasiId(int reservasiId) {
        this.reservasiId = reservasiId;
    }

    public int getMenuId() {
        return menuId;
    }

    public void setMenuId(int menuId) {
        this.menuId = menuId;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }

    public int getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(int subtotal) {
        this.subtotal = subtotal;
    }

    public String getNamaMenu() {
        return namaMenu;
    }

    public void setNamaMenu(String namaMenu) {
        this.namaMenu = namaMenu;
    }

    public int getHargaSatuan() {
        return hargaSatuan;
    }

    public void setHargaSatuan(int hargaSatuan) {
        this.hargaSatuan = hargaSatuan;
    }
}
