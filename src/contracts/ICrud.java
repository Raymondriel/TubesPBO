package contracts;

import exception.KostopiaException;
import java.sql.SQLException;
import java.util.List;

/** Kontrak CRUD untuk kelas DAO. */
public interface ICrud<T> {
    List<T> getAll() throws SQLException;
    void tambah(T data) throws SQLException, KostopiaException;
    void ubah(T data) throws SQLException, KostopiaException;
    void hapus(int id) throws SQLException, KostopiaException;
}
