package veterinaria.service;

import veterinaria.model.Mascota;
import veterinaria.util.JdbcUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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

    public int buscarId(Mascota mascota) throws SQLException {
        String sql = "SELECT id FROM mascota WHERE nombre = ? AND nombre_dueno = ?";
        try (Connection conexion = JdbcUtil.obtenerConexion();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, mascota.getNombre());
            consulta.setString(2, mascota.getNombreDueno());
            try (ResultSet resultado = consulta.executeQuery()) {
                if (resultado.next()) {
                    return resultado.getInt("id");
                }
                throw new SQLException("No se encontró la mascota " + mascota.getNombre());
            }
        }
    }

    public void registrarVisita(int mascotaId, LocalDate fecha, String motivo, BigDecimal importe)
            throws SQLException {
        String actualizarMascota = "UPDATE mascota SET ultima_visita = ? WHERE id = ?";
        String insertarVisita = "INSERT INTO visita (fecha, motivo, importe, mascota_id) VALUES (?, ?, ?, ?)";

        try (Connection conexion = JdbcUtil.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement actualizar = conexion.prepareStatement(actualizarMascota);
                 PreparedStatement insertar = conexion.prepareStatement(insertarVisita)) {
                actualizar.setObject(1, fecha);
                actualizar.setInt(2, mascotaId);
                if (actualizar.executeUpdate() == 0) {
                    throw new SQLException("No existe la mascota con id " + mascotaId + ".");
                }
                insertar.setObject(1, fecha);
                insertar.setString(2, motivo);
                insertar.setBigDecimal(3, importe);
                insertar.setInt(4, mascotaId);
                insertar.executeUpdate();
                conexion.commit();
            } catch (SQLException | RuntimeException fallo) {
                revertir(conexion, fallo);
                throw fallo;
            }
        }
    }

    public Map<Integer, BigDecimal> facturacionPorMascota() throws SQLException {
        String sql = """
                SELECT m.id, COALESCE(SUM(v.importe), 0) AS total
                FROM mascota m
                LEFT JOIN visita v ON v.mascota_id = m.id
                GROUP BY m.id
                ORDER BY m.id
                """;

        Map<Integer, BigDecimal> facturacion = new LinkedHashMap<>();
        try (Connection conexion = JdbcUtil.obtenerConexion();
             PreparedStatement consulta = conexion.prepareStatement(sql);
             ResultSet resultados = consulta.executeQuery()) {
            while (resultados.next()) {
                facturacion.put(resultados.getInt("id"), resultados.getBigDecimal("total"));
            }
        }
        return facturacion;
    }

    private static void revertir(Connection conexion, Exception fallo) {
        try {
            conexion.rollback();
        } catch (SQLException falloRollback) {
            fallo.addSuppressed(falloRollback);
        }
    }
}
