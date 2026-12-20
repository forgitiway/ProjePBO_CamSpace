import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PeminjamanDAO {

    public int ajukanPeminjaman(int idUser, String tanggalPinjam, String tanggalRencanaKembali,
                                Map<Integer, Integer> detailPeralatan) throws SQLException {
        String sqlHeader = "INSERT INTO peminjaman (id_user, tanggal_pinjam, tanggal_rencana_kembali, status) "
                         + "VALUES (?, ?, ?, 'MENUNGGU')";
        String sqlDetail = "INSERT INTO detail_peminjaman (id_peminjaman, id_peralatan, jumlah) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement stmtHeader = conn.prepareStatement(sqlHeader, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement stmtDetail = conn.prepareStatement(sqlDetail)) {

                stmtHeader.setInt(1, idUser);
                stmtHeader.setDate(2, Date.valueOf(tanggalPinjam));
                stmtHeader.setDate(3, Date.valueOf(tanggalRencanaKembali));
                stmtHeader.executeUpdate();

                int idPeminjaman = -1;
                try (ResultSet keys = stmtHeader.getGeneratedKeys()) {
                    if (keys.next()) {
                        idPeminjaman = keys.getInt(1);
                    }
                }

                if (idPeminjaman == -1) {
                    conn.rollback();
                    return -1;
                }

                if (detailPeralatan != null && !detailPeralatan.isEmpty()) {
                    for (Map.Entry<Integer, Integer> entry : detailPeralatan.entrySet()) {
                        stmtDetail.setInt(1, idPeminjaman);
                        stmtDetail.setInt(2, entry.getKey());
                        stmtDetail.setInt(3, entry.getValue());
                        stmtDetail.addBatch();
                    }
                    stmtDetail.executeBatch();
                }

                conn.commit();
                return idPeminjaman;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public Peminjaman findById(int idPeminjaman) throws SQLException {
        String sql = "SELECT p.id_peminjaman, p.id_user, p.tanggal_pinjam, p.tanggal_rencana_kembali, p.status, u.nama "
                   + "FROM peminjaman p JOIN users u ON p.id_user = u.id_user WHERE p.id_peminjaman = ?";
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

    public List<Peminjaman> findAll() throws SQLException {
        String sql = "SELECT p.id_peminjaman, p.id_user, p.tanggal_pinjam, p.tanggal_rencana_kembali, p.status, u.nama "
                   + "FROM peminjaman p JOIN users u ON p.id_user = u.id_user ORDER BY p.id_peminjaman DESC";
        List<Peminjaman> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Peminjaman> findByUser(int idUser) throws SQLException {
        String sql = "SELECT p.id_peminjaman, p.id_user, p.tanggal_pinjam, p.tanggal_rencana_kembali, p.status, u.nama "
                   + "FROM peminjaman p JOIN users u ON p.id_user = u.id_user WHERE p.id_user = ? ORDER BY p.id_peminjaman DESC";
        List<Peminjaman> list = new ArrayList<>();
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

    public List<Peminjaman> findByStatus(String status) throws SQLException {
        String sql = "SELECT p.id_peminjaman, p.id_user, p.tanggal_pinjam, p.tanggal_rencana_kembali, p.status, u.nama "
                   + "FROM peminjaman p JOIN users u ON p.id_user = u.id_user WHERE p.status = ? ORDER BY p.id_peminjaman DESC";
        List<Peminjaman> list = new ArrayList<>();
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

 
    public boolean setujuiPeminjaman(int idPeminjaman) throws SQLException {
        String sqlUpdateStatus = "UPDATE peminjaman SET status = 'DISETUJUI' "
                               + "WHERE id_peminjaman = ? AND status = 'MENUNGGU'";
        String sqlGetDetail = "SELECT id_peralatan, jumlah FROM detail_peminjaman WHERE id_peminjaman = ?";
        String sqlKurangiStok = "UPDATE peralatan SET stok = stok - ? "
                              + "WHERE id_peralatan = ? AND stok >= ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement stmtStatus = conn.prepareStatement(sqlUpdateStatus);
                 PreparedStatement stmtDetail = conn.prepareStatement(sqlGetDetail);
                 PreparedStatement stmtStok = conn.prepareStatement(sqlKurangiStok)) {

                stmtStatus.setInt(1, idPeminjaman);
                if (stmtStatus.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }

                stmtDetail.setInt(1, idPeminjaman);
                try (ResultSet rs = stmtDetail.executeQuery()) {
                    while (rs.next()) {
                        int idPeralatan = rs.getInt("id_peralatan");
                        int jumlah = rs.getInt("jumlah");

                        stmtStok.setInt(1, jumlah);
                        stmtStok.setInt(2, idPeralatan);
                        stmtStok.setInt(3, jumlah);
                        if (stmtStok.executeUpdate() == 0) {
                            conn.rollback();
                            return false;
                        }
                    }
                }

                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public boolean tolakPeminjaman(int idPeminjaman) throws SQLException {
        return updateStatus(idPeminjaman, "DITOLAK");
    }

    public boolean updateStatus(int idPeminjaman, String status) throws SQLException {
        String sql = "UPDATE peminjaman SET status = ? WHERE id_peminjaman = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, idPeminjaman);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean delete(int idPeminjaman) throws SQLException {
        String sqlDeleteDetail = "DELETE FROM detail_peminjaman WHERE id_peminjaman = ?";
        String sqlDeleteHeader = "DELETE FROM peminjaman WHERE id_peminjaman = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement stmtDetail = conn.prepareStatement(sqlDeleteDetail);
                 PreparedStatement stmtHeader = conn.prepareStatement(sqlDeleteHeader)) {
                stmtDetail.setInt(1, idPeminjaman);
                stmtDetail.executeUpdate();

                stmtHeader.setInt(1, idPeminjaman);
                boolean deleted = stmtHeader.executeUpdate() > 0;
                conn.commit();
                return deleted;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private Peminjaman mapRow(ResultSet rs) throws SQLException {
        int idPeminjaman = rs.getInt("id_peminjaman");
        int idUser = rs.getInt("id_user");
        String tanggalPinjam = rs.getString("tanggal_pinjam");
        String tanggalRencanaKembali = rs.getString("tanggal_rencana_kembali");
        String status = rs.getString("status");
        String namaPeminjam = rs.getString("nama");

        // Tabel peminjaman belum memiliki kolom tanggal_pengajuan terpisah, sementara gunakan tanggal_pinjam
        return new Peminjaman(
            idPeminjaman,
            idUser,
            tanggalPinjam,
            tanggalPinjam,
            tanggalRencanaKembali,
            status,
            namaPeminjam
        );
    }
}