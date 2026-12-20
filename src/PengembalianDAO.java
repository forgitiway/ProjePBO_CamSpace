
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PengembalianDAO {
    // Mengajukan pengembalian beserta detail kondisi barang
    public int ajukanPengembalian(
            int idPeminjaman,
            String tanggalKembali,
            String catatan,
            Map<Integer, Integer> detailPeralatan,
            Map<Integer, String> kondisiBarang) throws SQLException {

        if (detailPeralatan == null || detailPeralatan.isEmpty()
                || kondisiBarang == null
                || !detailPeralatan.keySet().equals(kondisiBarang.keySet())) {
            throw new IllegalArgumentException(
                    "Detail dan kondisi barang tidak valid."
            );
        }

        String sqlCekPeminjaman =
                "SELECT status FROM peminjaman "
                + "WHERE id_peminjaman = ? FOR UPDATE";

        String sqlCekPengembalian =
                "SELECT id_pengembalian FROM pengembalian "
                + "WHERE id_peminjaman = ?";

        String sqlAmbilDetail =
                "SELECT id_peralatan, jumlah "
                + "FROM detail_peminjaman "
                + "WHERE id_peminjaman = ?";

        String sqlHeader =
                "INSERT INTO pengembalian "
                + "(id_peminjaman, tanggal_kembali, catatan, status_pengembalian) "
                + "VALUES (?, ?, ?, 'MENUNGGU')";

        String sqlDetail =
                "INSERT INTO detail_pengembalian "
                + "(id_pengembalian, id_peralatan, jumlah, kondisi_kembali) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                try (PreparedStatement stmt = conn.prepareStatement(sqlCekPeminjaman)) {
                    stmt.setInt(1, idPeminjaman);

                    try (ResultSet rs = stmt.executeQuery()) {
                        if (!rs.next() || !"DISETUJUI".equals(rs.getString("status"))) {
                            throw new SQLException("Pengembalian hanya bisa diajukan " + "untuk peminjaman yang sudah disetujui.");
                        }
                    }
                }

                try (PreparedStatement stmt = conn.prepareStatement(sqlCekPengembalian)) {
                    stmt.setInt(1, idPeminjaman);

                    try (ResultSet rs = stmt.executeQuery()) {
                        if (rs.next()) {
                            throw new SQLException("Pengajuan pengembalian untuk peminjaman " + "ini sudah pernah dibuat.");
                        }
                    }
                }

                // 3. Mengambil detail barang yang dipinjam
                Map<Integer, Integer> detailDipinjam = new HashMap<>();
                try (PreparedStatement stmt = conn.prepareStatement(sqlAmbilDetail)) {
                    stmt.setInt(1, idPeminjaman);

                    try (ResultSet rs = stmt.executeQuery()) {
                        while (rs.next()) {
                            detailDipinjam.put(rs.getInt("id_peralatan"), rs.getInt("jumlah"));
                        }
                    }
                }

                if (detailDipinjam.isEmpty() || !detailDipinjam.equals(detailPeralatan)) {
                    throw new SQLException("Barang atau jumlah pengembalian " + "tidak sesuai dengan data peminjaman.");
                }

                // 4. Menyimpan data pengembalian
                int idPengembalian;

                try (PreparedStatement stmtHeader = conn.prepareStatement(sqlHeader, Statement.RETURN_GENERATED_KEYS)) {
                    stmtHeader.setInt(1, idPeminjaman);
                    stmtHeader.setDate(2, Date.valueOf(tanggalKembali));
                    stmtHeader.setString(3, catatan);
                    stmtHeader.executeUpdate();

                    try (ResultSet keys = stmtHeader.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Gagal mendapatkan ID pengembalian.");
                        }
                        idPengembalian = keys.getInt(1);
                    }
                }

                // 5. Menyimpan detail dan kondisi barang
                try (PreparedStatement stmtDetail = conn.prepareStatement(sqlDetail)) {
                    for (Map.Entry<Integer, Integer> entry : detailPeralatan.entrySet()) {

                        int idPeralatan = entry.getKey();
                        int jumlah = entry.getValue();

                        String kondisi = kondisiBarang.get(idPeralatan);

                        if (jumlah <= 0 || kondisi == null) {
                            throw new IllegalArgumentException("Jumlah atau kondisi barang tidak valid.");
                        }

                        kondisi = kondisi.trim().toUpperCase();

                        if (!kondisi.equals("BAIK") && !kondisi.equals("RUSAK") && !kondisi.equals("PERLU PERBAIKAN")) {
                            throw new IllegalArgumentException("Kondisi barang tidak dikenal.");
                        }

                        stmtDetail.setInt(1, idPengembalian);
                        stmtDetail.setInt(2, idPeralatan);
                        stmtDetail.setInt(3, jumlah);
                        stmtDetail.setString(4, kondisi);

                        stmtDetail.addBatch();
                    }
                    stmtDetail.executeBatch();
                }

                conn.commit();
                return idPengembalian;

            } catch (SQLException | RuntimeException ex) {
                conn.rollback();
                throw ex;

            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // Mengambil detail barang berdasarkan ID peminjaman
    public Map<Integer, Integer> ambilDetailPeminjaman(int idPeminjaman) throws SQLException {

        String sql =
                "SELECT id_peralatan, jumlah "
                + "FROM detail_peminjaman "
                + "WHERE id_peminjaman = ?";

        Map<Integer, Integer> detail = new LinkedHashMap<>();

        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idPeminjaman);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    detail.put(rs.getInt("id_peralatan"), rs.getInt("jumlah")
                    );
                }
            }
        }

        return detail;
    }

    // Mengambil seluruh data pengembalian
    public List<Pengembalian> findAll() throws SQLException {

        String sql = "SELECT * FROM pengembalian " + "ORDER BY id_pengembalian DESC";

        List<Pengembalian> list = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    // Mengambil pengembalian berdasarkan pengguna
    public List<Pengembalian> findByUser(int idUser)
            throws SQLException {

        String sql =
                "SELECT pg.* FROM pengembalian pg "
                + "JOIN peminjaman pm "
                + "ON pg.id_peminjaman = pm.id_peminjaman "
                + "WHERE pm.id_user = ? "
                + "ORDER BY pg.id_pengembalian DESC";

        List<Pengembalian> list = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idUser);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    // Mengambil pengembalian berdasarkan ID peminjaman
    public Pengembalian findByPeminjaman(int idPeminjaman)
            throws SQLException {

        String sql = "SELECT * FROM pengembalian " + "WHERE id_peminjaman = ?";

        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idPeminjaman);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    // Mengambil pengembalian berdasarkan status
    public List<Pengembalian> findByStatus(String status)
            throws SQLException {

        String sql =
                "SELECT * FROM pengembalian "
                + "WHERE status_pengembalian = ? "
                + "ORDER BY id_pengembalian DESC";

        List<Pengembalian> list = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    // Mengubah hasil query menjadi Pengembalian
    private Pengembalian mapRow(ResultSet rs) throws SQLException {
        return new Pengembalian(
                rs.getInt("id_pengembalian"),
                rs.getInt("id_peminjaman"),
                rs.getString("tanggal_kembali"),
                rs.getString("catatan"),
                rs.getString("status_pengembalian")
        );
    }

    // Menyetujui pengembalian oleh admin
    public boolean setujuiPengembalian(int idPengembalian)
            throws SQLException {

        String sqlUpdatePengembalian =
                "UPDATE pengembalian "
                + "SET status_pengembalian = 'DISETUJUI' "
                + "WHERE id_pengembalian = ? "
                + "AND status_pengembalian = 'MENUNGGU'";

        String sqlAmbilPeminjaman =
                "SELECT id_peminjaman FROM pengembalian "
                + "WHERE id_pengembalian = ?";

        String sqlAmbilDetail =
                "SELECT id_peralatan, jumlah, kondisi_kembali "
                + "FROM detail_pengembalian "
                + "WHERE id_pengembalian = ?";

        String sqlTambahStok =
                "UPDATE peralatan SET stok = stok + ? "
                + "WHERE id_peralatan = ?";

        String sqlUpdatePeminjaman =
                "UPDATE peminjaman "
                + "SET status = 'DIKEMBALIKAN' "
                + "WHERE id_peminjaman = ? "
                + "AND status = 'DISETUJUI'";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                try (PreparedStatement stmt = conn.prepareStatement(sqlUpdatePengembalian)) {
                    stmt.setInt(1, idPengembalian);

                    if (stmt.executeUpdate() == 0) {
                        conn.rollback();
                        return false;
                    }
                }

                int idPeminjaman;
                try (PreparedStatement stmt = conn.prepareStatement(sqlAmbilPeminjaman)) {
                    stmt.setInt(1, idPengembalian);

                    try (ResultSet rs = stmt.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }
                        idPeminjaman = rs.getInt("id_peminjaman");
                    }
                }

                try (PreparedStatement stmt = conn.prepareStatement(sqlUpdatePeminjaman)) {
                    stmt.setInt(1, idPeminjaman);

                    if (stmt.executeUpdate() == 0) {
                        conn.rollback();
                        return false;
                    }
                }

                int jumlahDetail = 0;
                try (PreparedStatement stmtDetail = conn.prepareStatement(sqlAmbilDetail);
                    PreparedStatement stmtStok = conn.prepareStatement(sqlTambahStok)) {
                    stmtDetail.setInt(1, idPengembalian);

                    try (ResultSet rs = stmtDetail.executeQuery()) {
                        while (rs.next()) {
                            jumlahDetail++;

                            int idPeralatan = rs.getInt("id_peralatan");
                            int jumlah = rs.getInt("jumlah");
                            String kondisi = rs.getString("kondisi_kembali");

                            if ("BAIK".equalsIgnoreCase(kondisi)) {
                                stmtStok.setInt(1, jumlah);
                                stmtStok.setInt(2, idPeralatan);
                                if (stmtStok.executeUpdate() == 0) {
                                    throw new SQLException("Gagal memperbarui stok peralatan.");
                                }
                            }
                        }
                    }
                }

                if (jumlahDetail == 0) {
                    throw new SQLException("Detail pengembalian tidak ditemukan.");
                }
                conn.commit();
                return true;

            } catch (SQLException | RuntimeException ex) {
                conn.rollback();
                throw ex;

            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // Menolak pengembalian oleh admin
    public boolean tolakPengembalian(int idPengembalian)
            throws SQLException {

        String sql =
                "UPDATE pengembalian "
                + "SET status_pengembalian = 'DITOLAK' "
                + "WHERE id_pengembalian = ? "
                + "AND status_pengembalian = 'MENUNGGU'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idPengembalian);

            return stmt.executeUpdate() > 0;
        }
    }
}