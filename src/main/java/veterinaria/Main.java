package veterinaria;

import org.hibernate.SessionFactory;
import veterinaria.model.Mascota;
import veterinaria.model.Visita;
import veterinaria.service.FicherosService;
import veterinaria.service.HibernateService;
import veterinaria.service.JdbcService;
import veterinaria.util.HibernateUtil;
import veterinaria.util.JdbcUtil;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException, SQLException {
        FicherosService ficheros = new FicherosService();
        List<Mascota> mascotas = ficheros.leerMascotas();
        System.out.println("H1 - Lectura del JSON");
        int totalVisitas = 0;
        for (Mascota mascota : mascotas) {
            mostrarFicha(mascota);
            totalVisitas += mascota.getVisitas().size();
        }
        System.out.printf("Total: %d mascotas y %d visitas%n", mascotas.size(), totalVisitas);

        System.out.println("H2 - Agendas");
        for (LocalDate fecha : List.of(LocalDate.of(2025, 11, 10), LocalDate.of(2025, 1, 10))) {
            Path destino = Path.of("agenda-" + fecha + ".txt");
            ficheros.generarAgenda(mascotas, fecha, destino);
            System.out.println(destino);
        }

        JdbcService jdbc = new JdbcService();
        System.out.println("H3 - Mascotas insertadas: " + jdbc.importarMascotas(mascotas));
        int repetidas = jdbc.importarMascotas(mascotas);
        System.out.println("Insertadas al repetir: " + repetidas);
        if (repetidas != 0) {
            throw new IllegalStateException("La importación ha duplicado mascotas.");
        }

        int destinoId = jdbc.buscarId(mascotas.getFirst());
        System.out.println("H4 - Registro de visita y rollback");
        comprobarRegistro(jdbc, destinoId);

        System.out.println("H5 - Facturación");
        for (var entrada : jdbc.facturacionPorMascota().entrySet()) {
            System.out.printf("Mascota %d: %s EUR%n", entrada.getKey(), entrada.getValue());
        }

        try (SessionFactory fabrica = HibernateUtil.obtenerSessionFactory()) {
            HibernateService hibernate = new HibernateService(fabrica);
            Mascota toby = crearMascotaConVisitas();
            int origenId = hibernate.guardarMascotaConVisitas(toby);
            System.out.println("H6 - Mascota guardada en cascada: " + origenId);

            System.out.println("H7 - Ficha completa");
            Mascota ficha = hibernate.buscarFichaCompleta(origenId);
            mostrarFicha(ficha);
            if (ficha.getVisitas().size() != 2) {
                throw new IllegalStateException("Faltan visitas en la ficha de Toby.");
            }

            int visitaId = ficha.getVisitas().getFirst().getId();
            hibernate.moverVisita(visitaId, destinoId);
            System.out.println("H8 - Traslado de la visita " + visitaId);
            Mascota origen = hibernate.buscarFichaCompleta(origenId);
            Mascota destino = hibernate.buscarFichaCompleta(destinoId);
            if (contieneVisita(origen, visitaId) || !contieneVisita(destino, visitaId)) {
                throw new IllegalStateException("La visita no se ha trasladado al destino.");
            }
            mostrarFicha(origen);
            mostrarFicha(destino);

            System.out.println("H9 - Visitas de más de 26 EUR");
            for (Visita visita : hibernate.visitasCaras(new BigDecimal("26.00"))) {
                Mascota mascota = visita.getMascota();
                System.out.printf("%s | %s | %s EUR | %s | %s%n", visita.getFecha(), visita.getMotivo(),
                        visita.getImporte(), mascota.getNombre(), mascota.getNombreDueno());
            }
        }
    }

    private static void comprobarRegistro(JdbcService jdbc, int id) throws SQLException {
        LocalDate hoy = LocalDate.now();
        String sql = """
                SELECT m.ultima_visita, COUNT(v.id) AS visitas
                FROM mascota m LEFT JOIN visita v ON v.mascota_id = m.id
                WHERE m.id = ?
                GROUP BY m.id, m.ultima_visita
                """;
        try (Connection conexion = JdbcUtil.obtenerConexion();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, id);
            int iniciales;
            try (ResultSet fila = consulta.executeQuery()) {
                if (!fila.next()) {
                    throw new IllegalStateException("Falta la mascota de prueba.");
                }
                iniciales = fila.getInt("visitas");
            }

            jdbc.registrarVisita(id, hoy, "Revisión general", new BigDecimal("35.50"));
            probarImporteNulo(jdbc, id, hoy.plusDays(1));
            try (ResultSet fila = consulta.executeQuery()) {
                if (!fila.next() || !hoy.equals(fila.getObject("ultima_visita", LocalDate.class))
                        || fila.getInt("visitas") != iniciales + 1) {
                    throw new IllegalStateException("La fecha o el número de visitas son incorrectos.");
                }
            }
        }
        System.out.println("Rollback comprobado. Última visita: " + hoy);
    }

    private static void probarImporteNulo(JdbcService jdbc, int id, LocalDate fecha) throws SQLException {
        // El UPDATE cambia la fecha, pero el INSERT falla porque importe es NOT NULL.
        try {
            jdbc.registrarVisita(id, fecha, "Prueba de rollback", null);
            throw new IllegalStateException("Se ha aceptado una visita sin importe.");
        } catch (SQLIntegrityConstraintViolationException fallo) {
            if (fallo.getErrorCode() != 1048 || fallo.getSuppressed().length > 0) {
                throw fallo;
            }
        }
    }

    private static boolean contieneVisita(Mascota mascota, int id) {
        for (Visita visita : mascota.getVisitas()) {
            if (visita.getId() == id) {
                return true;
            }
        }
        return false;
    }

    private static void mostrarFicha(Mascota mascota) {
        System.out.printf("%s (id %d), %s, nacimiento %s, última visita %s%n", mascota.getNombre(),
                mascota.getId(), mascota.getEspecie(), mascota.getFechaNacimiento(), mascota.getUltimaVisita());
        System.out.printf("Dueño: %s | Teléfono: %s | Visitas: %d%n",
                mascota.getNombreDueno(), mascota.getTelefonoDueno(), mascota.getVisitas().size());
        for (Visita visita : mascota.getVisitas()) {
            System.out.printf("  %d | %s | %s | %s EUR%n", visita.getId(), visita.getFecha(),
                    visita.getMotivo(), visita.getImporte());
        }
    }

    private static Mascota crearMascotaConVisitas() {
        Mascota mascota = new Mascota();
        mascota.setNombre("Toby");
        mascota.setEspecie("Perro");
        mascota.setNombreDueno("Marina Vega");
        mascota.setFechaNacimiento(LocalDate.of(2021, 6, 14));
        mascota.setUltimaVisita(LocalDate.of(2026, 12, 10));
        mascota.addVisita(crearVisita(LocalDate.of(2026, 12, 1), "Revisión general", "26.00"));
        mascota.addVisita(crearVisita(mascota.getUltimaVisita(), "Vacunación", "42.50"));
        return mascota;
    }

    private static Visita crearVisita(LocalDate fecha, String motivo, String importe) {
        Visita visita = new Visita();
        visita.setFecha(fecha);
        visita.setMotivo(motivo);
        visita.setImporte(new BigDecimal(importe));
        return visita;
    }
}
