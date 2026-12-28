package contracts;

import exception.KostopiaException;
import java.sql.SQLException;
import java.util.List;

public interface ICrud<T> {
    List<T> getAll() throws SQLException;

    void tambah(T data) throws KostopiaException, SQLException;

    void ubah(T data) throws KostopiaException, SQLException;

    void hapus(int id) throws KostopiaException, SQLException;
}
