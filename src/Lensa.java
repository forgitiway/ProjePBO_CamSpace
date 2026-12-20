public class Lensa extends Peralatan {

    public Lensa(int id, int idKategori, String nama,
                 String deskripsi, int stok, String kondisi) {

        super(id, idKategori, nama, deskripsi, stok, kondisi);
    }

    @Override
    public String getJenis() {
        return "Lensa";
    }
}