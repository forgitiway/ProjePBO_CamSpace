import java.sql.SQLException;
import java.util.List;

/**
 * Interface KelolaData sesuai modul PBO untuk operasi CRUD standar.
 */
public interface KelolaData<T> {
    boolean tambah(T data) throws SQLException;
    boolean ubah(T data) throws SQLException;
    boolean hapus(int id) throws SQLException;
    List<T> tampilkanSemua() throws SQLException;
}
