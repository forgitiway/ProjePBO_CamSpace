public class Peminjaman {

    private int idPeminjaman;
    private int idPeminjam;
    private String tanggalPengajuan;
    private String tanggalPinjam;
    private String tanggalRencanaKembali;
    private String status;
    private String namaPeminjam;

    public Peminjaman(int idPeminjaman, int idPeminjam, String tanggalPengajuan, String tanggalPinjam, String tanggalRencanaKembali, String status, String namaPeminjam) {

        this.idPeminjaman = idPeminjaman;
        this.idPeminjam = idPeminjam;
        this.tanggalPengajuan = tanggalPengajuan;
        this.tanggalPinjam = tanggalPinjam;
        this.tanggalRencanaKembali = tanggalRencanaKembali;
        this.status = status;
        this.namaPeminjam = namaPeminjam;
    }

    public int getIdPeminjaman() {
        return idPeminjaman;
    }
     public String getNamaPeminjam() {
        return namaPeminjam;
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