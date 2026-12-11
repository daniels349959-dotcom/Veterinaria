package veterinaria.service;

import veterinaria.model.Mascota;
import veterinaria.util.JdbcUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public class JdbcService {
    public int importarMascotas(List<Mascota> mascotas) throws SQLException {
        String sql = """
                INSERT INTO mascota (nombre, especie, fecha_nacimiento, nombre_dueno, telefono_dueno, ultima_visita)
                SELECT ?, ?, ?, ?, ?, ?
                WHERE NOT EXISTS (
                    SELECT 1 FROM mascota WHERE nombre = ? AND nombre_dueno = ?
                )
                """;

        try (Connection conexion = JdbcUtil.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                int insertadas = 0;
                for (Mascota mascota : mascotas) {
                    sentencia.setString(1, mascota.getNombre());
                    sentencia.setString(2, mascota.getEspecie());
                    sentencia.setObject(3, mascota.getFechaNacimiento());
                    sentencia.setString(4, mascota.getNombreDueno());
                    sentencia.setString(5, mascota.getTelefonoDueno());
                    sentencia.setObject(6, mascota.getUltimaVisita());
                    sentencia.setString(7, mascota.getNombre());
                    sentencia.setString(8, mascota.getNombreDueno());
                    insertadas += sentencia.executeUpdate();
                }
                conexion.commit();
                return insertadas;
            } catch (SQLException | RuntimeException fallo) {
                revertir(conexion, fallo);
                throw fallo;
            }
        }
    }

    private static void revertir(Connection conexion, Exception fallo) {
        try {
            conexion.rollback();
        } catch (SQLException falloRollback) {
            fallo.addSuppressed(falloRollback);
        }
    }
}
