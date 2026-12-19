public abstract class Pengguna {
    protected int idPengguna;
    protected String nama;
    protected String username;
    protected String password;

    public Pengguna(int idPengguna, String nama, String username, String password) {
        this.idPengguna = idPengguna;
        this.nama = nama;
        this.username = username;
        this.password = password;
    }

    public abstract void tampilkanInformasi();

    public abstract String getRole();

    public int getIdPengguna() {
        return idPengguna;
    }

    public String getNama() {
        return nama;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}
