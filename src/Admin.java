public class Admin extends Pengguna {
    public Admin(int idPengguna, String nama, String username, String password) {
        super(idPengguna, nama, username, password);
    }

    @Override
    public void tampilkanInformasi() {
        System.out.println("Role: Admin");
        System.out.println("Nama: " + nama);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }
}
