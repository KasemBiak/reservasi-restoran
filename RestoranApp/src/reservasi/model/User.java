package reservasi.model;

public class User {

    private int id;
    private String nama;
    private String username;
    private String password;
    private String noHp;
    private String role;

    public User() {
    }

    public User(String nama, String username, String password, String noHp, String role) {
        this.nama = nama;
        this.username = username;
        this.password = password;
        this.noHp = noHp;
        this.role = role;
    }

    public User(int id, String nama, String username, String password, String noHp, String role) {
        this.id = id;
        this.nama = nama;
        this.username = username;
        this.password = password;
        this.noHp = noHp;
        this.role = role;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return nama + " (" + username + ")";
    }
}
