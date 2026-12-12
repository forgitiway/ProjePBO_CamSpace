public class Pengembalian {

    private int idPengembalian;
    private int idPeminjaman;
    private String tanggalKembali;
    private String kondisiBarang;
    private String catatan;

    public Pengembalian(int idPengembalian, int idPeminjaman, String tanggalKembali, String kondisiBarang, String catatan) {

        this.idPengembalian = idPengembalian;
        this.idPeminjaman = idPeminjaman;
        this.tanggalKembali = tanggalKembali;
        this.kondisiBarang = kondisiBarang;
        this.catatan = catatan;
    }

    public int getIdPengembalian() {
        return idPengembalian;
    }

    public int getIdPeminjaman() {
        return idPeminjaman;
    }

    public String getTanggalKembali() {
        return tanggalKembali;
    }

    public String getKondisiBarang() {
        return kondisiBarang;
    }

    public String getCatatan() {
        return catatan;
    }
}