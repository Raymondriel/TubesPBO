package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/** Bantuan kecil untuk INSERT, UPDATE, DELETE. */
public final class Db {
    private Db() {
    }

    public static int jalankan(String sql, Object... param) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return jalankan(conn, sql, param);
        }
    }

    public static int jalankan(Connection conn, String sql, Object... param) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < param.length; i++) {
                ps.setObject(i + 1, param[i]);
            }
            return ps.executeUpdate();
        }
    }
}
