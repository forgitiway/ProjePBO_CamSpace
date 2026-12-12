public abstract class Peralatan {

    protected int id;
    protected int idKategori;
    protected String nama;
    protected String deskripsi;
    protected int stok;
    protected String kondisi;

    public Peralatan(int id, int idKategori, String nama, String deskripsi, int stok, String kondisi) {
        this.id = id;
        this.idKategori = idKategori;
        this.nama = nama;
        this.deskripsi = deskripsi;
        this.stok = stok;
        this.kondisi = kondisi;
    }

    public abstract String getJenis();

    public void tampilkanDetail() {
        System.out.println("Nama: " + nama);
        System.out.println("Deskripsi: " + deskripsi);
        System.out.println("Stok: " + stok);
        System.out.println("Kondisi: " + kondisi);
    }

    public int getId() {
        return id;
    }

    public int getIdKategori() {
        return idKategori;
    }

    public String getNama() {
        return nama;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public int getStok() {
        return stok;
    }

    public String getKondisi() {
        return kondisi;
    }
}
