import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PeralatanDAO implements KelolaData<Peralatan> {

    @Override
    public boolean tambah(Peralatan data) throws SQLException {
        return insert(data) > 0;
    }

    @Override
    public boolean ubah(Peralatan data) throws SQLException {
        return update(data);
    }

    @Override
    public boolean hapus(int id) throws SQLException {
        return delete(id);
    }

    @Override
    public List<Peralatan> tampilkanSemua() throws SQLException {
        return findAll();
    }

    public int insert(Peralatan peralatan) throws SQLException {
        String sql = "INSERT INTO peralatan (id_kategori, nama, jenis, stok, kondisi, deskripsi) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, peralatan.getIdKategori());
            stmt.setString(2, peralatan.getNama());
            stmt.setString(3, peralatan.getJenis().toUpperCase());
            stmt.setInt(4, peralatan.getStok());
            stmt.setString(5, peralatan.getKondisi());
            stmt.setString(6, peralatan.getDeskripsi());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return -1;
    }

    public Peralatan findById(int idPeralatan) throws SQLException {
        String sql = "SELECT id_peralatan, id_kategori, nama, jenis, stok, kondisi, deskripsi "
                   + "FROM peralatan WHERE id_peralatan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idPeralatan);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Peralatan> findAll() throws SQLException {
        String sql = "SELECT id_peralatan, id_kategori, nama, jenis, stok, kondisi, deskripsi "
                   + "FROM peralatan ORDER BY id_peralatan";
        List<Peralatan> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Peralatan> findByKategori(int idKategori) throws SQLException {
        String sql = "SELECT id_peralatan, id_kategori, nama, jenis, stok, kondisi, deskripsi "
                   + "FROM peralatan WHERE id_kategori = ? ORDER BY nama";
        List<Peralatan> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idKategori);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Peralatan> searchByNama(String keyword) throws SQLException {
        String sql = "SELECT id_peralatan, id_kategori, nama, jenis, stok, kondisi, deskripsi "
                   + "FROM peralatan WHERE nama LIKE ? OR jenis LIKE ? OR deskripsi LIKE ? "
                   + "ORDER BY id_peralatan";
        List<Peralatan> list = new ArrayList<>();
        String pattern = "%" + keyword + "%";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);
            stmt.setString(3, pattern);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public boolean update(Peralatan peralatan) throws SQLException {
        String sql = "UPDATE peralatan SET id_kategori = ?, nama = ?, jenis = ?, stok = ?, "
                   + "kondisi = ?, deskripsi = ? WHERE id_peralatan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, peralatan.getIdKategori());
            stmt.setString(2, peralatan.getNama());
            stmt.setString(3, peralatan.getJenis().toUpperCase());
            stmt.setInt(4, peralatan.getStok());
            stmt.setString(5, peralatan.getKondisi());
            stmt.setString(6, peralatan.getDeskripsi());
            stmt.setInt(7, peralatan.getId());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean updateStok(int idPeralatan, int stokBaru) throws SQLException {
        String sql = "UPDATE peralatan SET stok = ? WHERE id_peralatan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, stokBaru);
            stmt.setInt(2, idPeralatan);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean delete(int idPeralatan) throws SQLException {
        String sql = "DELETE FROM peralatan WHERE id_peralatan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idPeralatan);
            return stmt.executeUpdate() > 0;
        }
    }

    private Peralatan mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_peralatan");
        int idKategori = rs.getInt("id_kategori");
        String nama = rs.getString("nama");
        String jenis = rs.getString("jenis");
        int stok = rs.getInt("stok");
        String kondisi = rs.getString("kondisi");
        String deskripsi = rs.getString("deskripsi");

        if ("KAMERA".equalsIgnoreCase(jenis)) {
            return new Kamera(id, idKategori, nama, deskripsi, stok, kondisi);
        } else if ("LENSA".equalsIgnoreCase(jenis)) {
            return new Lensa(id, idKategori, nama, deskripsi, stok, kondisi);
        } else if ("TRIPOD".equalsIgnoreCase(jenis)
                || (nama != null && nama.toLowerCase().contains("tripod"))) {
            return new Tripod(id, idKategori, nama, deskripsi, stok, kondisi);
        }

        return new Aksesori(id, idKategori, nama, deskripsi, stok, kondisi);
    }
}