public class Peminjaman {

    private int idPeminjaman;
    private int idPeminjam;
    private String tanggalPengajuan;
    private String tanggalPinjam;
    private String tanggalRencanaKembali;
    private String status;

    public Peminjaman(int idPeminjaman, int idPeminjam, String tanggalPengajuan, String tanggalPinjam, String tanggalRencanaKembali, String status) {

        this.idPeminjaman = idPeminjaman;
        this.idPeminjam = idPeminjam;
        this.tanggalPengajuan = tanggalPengajuan;
        this.tanggalPinjam = tanggalPinjam;
        this.tanggalRencanaKembali = tanggalRencanaKembali;
        this.status = status;
    }

    public int getIdPeminjaman() {
        return idPeminjaman;
    }

    public int getIdPeminjam() {
        return idPeminjam;
    }

    public String getTanggalPengajuan() {
        return tanggalPengajuan;
    }

    public String getTanggalPinjam() {
        return tanggalPinjam;
    }

    public String getTanggalRencanaKembali() {
        return tanggalRencanaKembali;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}