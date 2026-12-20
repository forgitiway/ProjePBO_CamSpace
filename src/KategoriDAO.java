import java.sql.*;
import java.util.*;

public class KategoriDAO {
    public static class Kategori {
        private final int id;
        private final String nama;
        private final String deskripsi;

        public Kategori(int id, String nama, String deskripsi) {
            this.id = id;
            this.nama = nama;
            this.deskripsi = deskripsi;
        }

        public int getId() {
            return id;
        }

        public String getNama() {
            return nama;
        }

        public String getDeskripsi() {
            return deskripsi;
        }

        @Override
        public String toString() {
            return nama;
        }
    }

    public List<Kategori> findAll() throws SQLException {
        List<Kategori> rows = new ArrayList<>();
        String sql = "SELECT id_kategori,nama_kategori,deskripsi FROM kategori ORDER BY nama_kategori";

        try (
            Connection c = DatabaseConnection.getConnection();
            PreparedStatement p = c.prepareStatement(sql);
            ResultSet r = p.executeQuery()
        ) {
            while (r.next()) {
                rows.add(new Kategori(r.getInt(1), r.getString(2), r.getString(3)));
            }
        }
        return rows;
    }

    public int insert(String nama, String deskripsi) throws SQLException {
        String sql = "INSERT INTO kategori(nama_kategori,deskripsi) VALUES(?,?)";

        try (
            Connection c = DatabaseConnection.getConnection();
            PreparedStatement p = c.prepareStatement(
                sql,
                Statement.RETURN_GENERATED_KEYS
            )
        ) {
            p.setString(1, nama);
            p.setString(2, deskripsi);
            p.executeUpdate();
            try (ResultSet r = p.getGeneratedKeys()) {
                if (r.next()) { return r.getInt(1);}
            }
        }
        return -1; 
    }

    public boolean update(int id, String nama, String deskripsi) throws SQLException {
        try (
            Connection c = DatabaseConnection.getConnection();
            PreparedStatement p = c.prepareStatement(
                "UPDATE kategori SET nama_kategori=?,deskripsi=? WHERE id_kategori=?"
            )
        ) {
            p.setString(1, nama);
            p.setString(2, deskripsi);
            p.setInt(3, id);
            return p.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (
            Connection c = DatabaseConnection.getConnection();
            PreparedStatement p = c.prepareStatement(
                "DELETE FROM kategori WHERE id_kategori=?"
            )
        ) {
            p.setInt(1, id);
            return p.executeUpdate() > 0;
        }
    }
}