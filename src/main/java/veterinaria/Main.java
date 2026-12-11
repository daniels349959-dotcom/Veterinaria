package veterinaria;

import veterinaria.model.Mascota;
import veterinaria.model.Visita;
import veterinaria.service.FicherosService;
import veterinaria.service.JdbcService;

import java.io.IOException;
import java.sql.SQLException;
import java.nio.file.Path;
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
}
