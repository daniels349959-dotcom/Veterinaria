package veterinaria.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class JdbcUtil {
    static final String URL = "jdbc:mysql://localhost:"
            + System.getenv().getOrDefault("VETERINARIA_DB_PORT", "3306") + "/veterinaria";
    static final String USUARIO = System.getenv("VETERINARIA_DB_USER");
    static final String PASSWORD = System.getenv("VETERINARIA_DB_PASSWORD");

    private JdbcUtil() {
    }

    public static Connection obtenerConexion() throws SQLException {
        if (USUARIO == null || USUARIO.isBlank() || PASSWORD == null) {
            throw new SQLException("Configura VETERINARIA_DB_USER y VETERINARIA_DB_PASSWORD.");
        }
        return DriverManager.getConnection(URL, USUARIO, PASSWORD);
    }
}
