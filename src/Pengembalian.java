
public class Pengembalian {

    private int idPengembalian;
    private int idPeminjaman;
    private String tanggalKembali;
    private String catatan;
    private String statusPengembalian;

    public Pengembalian(int idPengembalian, int idPeminjaman,
                        String tanggalKembali, String catatan,
                        String statusPengembalian) {

        this.idPengembalian = idPengembalian;
        this.idPeminjaman = idPeminjaman;
        this.tanggalKembali = tanggalKembali;
        this.catatan = catatan;
        this.statusPengembalian = statusPengembalian;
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

    public String getCatatan() {
        return catatan;
    }

    public String getStatusPengembalian() {
        return statusPengembalian;
    }

    public void setStatusPengembalian(String statusPengembalian) {
        this.statusPengembalian = statusPengembalian;
    }
}
