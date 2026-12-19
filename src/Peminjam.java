public class Peminjam extends Pengguna {
    public Peminjam(int idPengguna, String nama, String username, String password) {
        super(idPengguna, nama, username, password);
    }

    @Override
    public void tampilkanInformasi() {
        System.out.println("Role: Peminjam");
        System.out.println("Nama: " + nama);
    }

    @Override
    public String getRole() {
        return "PEMINJAM";
    }
}
