public class Tripod extends Peralatan {

    public Tripod(int id, int idKategori, String nama, String deskripsi, int stok, String kondisi) {
        super(id, idKategori, nama, deskripsi, stok, kondisi);
    }

    @Override
    public String getJenis() {
        return "Tripod";
    }
}