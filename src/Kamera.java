public class Kamera extends Peralatan {

    public Kamera(int id, int idKategori, String nama, String deskripsi, int stok, String kondisi) {
        super(id, idKategori, nama, deskripsi, stok, kondisi);
    }

    @Override
    public String getJenis() {
        return "Kamera";
    }
}
