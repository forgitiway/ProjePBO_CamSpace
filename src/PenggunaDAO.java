import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.mindrot.jbcrypt.BCrypt;

public class PenggunaDAO implements KelolaData<Pengguna> {

    @Override
    public boolean tambah(Pengguna data) throws SQLException {
        return insert(data.getNama(), data.getUsername(), data.getPassword(), data.getRole()) > 0;
    }

    @Override
    public boolean ubah(Pengguna data) throws SQLException {
        return update(data.getIdPengguna(), data.getNama(), data.getUsername(), data.getRole());
    }

    @Override
    public boolean hapus(int id) throws SQLException {
        return delete(id);
    }

    @Override
    public List<Pengguna> tampilkanSemua() throws SQLException {
        return findAll();
    }

    public Pengguna login(String username, String plainPassword) throws SQLException {
        String sql = "SELECT id_user, nama, username, password, role FROM users WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String storedPassword = rs.getString("password");
                    if (storedPassword != null) {
                        boolean valid = storedPassword.startsWith("$2")
                                ? BCrypt.checkpw(plainPassword, storedPassword)
                                : plainPassword.equals(storedPassword);
                        if (valid) {
                            return mapRow(rs);
                        }
                    }
                }
            }
        }
        return null;
    }

    public int register(String nama, String username, String plainPassword) throws SQLException {
        return insert(nama, username, plainPassword, "PEMINJAM");
    }

    public int insert(String nama, String username, String plainPassword, String role) throws SQLException {
        String sql = "INSERT INTO users (nama, username, password, role) VALUES (?, ?, ?, ?)";
        String passwordHash = BCrypt.hashpw(plainPassword, BCrypt.gensalt(10));

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, nama);
            stmt.setString(2, username);
            stmt.setString(3, passwordHash);
            stmt.setString(4, role);
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return -1;
    }

    public Pengguna findById(int idUser) throws SQLException {
        String sql = "SELECT id_user, nama, username, password, role FROM users WHERE id_user = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idUser);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public Pengguna findByUsername(String username) throws SQLException {
        String sql = "SELECT id_user, nama, username, password, role FROM users WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Pengguna> findAll() throws SQLException {
        String sql = "SELECT id_user, nama, username, password, role FROM users ORDER BY id_user";
        List<Pengguna> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public boolean update(int idUser, String nama, String username, String role) throws SQLException {
        String sql = "UPDATE users SET nama = ?, username = ?, role = ? WHERE id_user = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nama);
            stmt.setString(2, username);
            stmt.setString(3, role);
            stmt.setInt(4, idUser);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean updatePassword(int idUser, String newPlainPassword) throws SQLException {
        String sql = "UPDATE users SET password = ? WHERE id_user = ?";
        String passwordHash = BCrypt.hashpw(newPlainPassword, BCrypt.gensalt(10));
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, passwordHash);
            stmt.setInt(2, idUser);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean delete(int idUser) throws SQLException {
        String sql = "DELETE FROM users WHERE id_user = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idUser);
            return stmt.executeUpdate() > 0;
        }
    }

    private Pengguna mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_user");
        String nama = rs.getString("nama");
        String username = rs.getString("username");
        String password = rs.getString("password");
        String role = rs.getString("role");

        if ("ADMIN".equalsIgnoreCase(role)) {
            return new Admin(id, nama, username, password);
        }
        return new Peminjam(id, nama, username, password);
    }
}