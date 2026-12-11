package veterinaria.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import veterinaria.model.Mascota;
import veterinaria.model.Visita;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class FicherosService {
    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    public List<Mascota> leerMascotas() throws IOException {
        try (InputStream entrada = FicherosService.class.getResourceAsStream("/mascotas.json")) {
            if (entrada == null) {
                throw new FileNotFoundException("No se encontró mascotas.json entre los recursos de la aplicación.");
            }

            Mascota[] mascotas = mapper.readValue(entrada, Mascota[].class);
            return new ArrayList<>(Arrays.asList(mascotas));
        }
    }

    public void generarAgenda(List<Mascota> mascotas, LocalDate fecha, Path destino) throws IOException {
        List<Mascota> mascotasOrdenadas = new ArrayList<>(mascotas);
        mascotasOrdenadas.sort(Comparator.comparing(Mascota::getNombre, String.CASE_INSENSITIVE_ORDER));

        String cabecera = "AGENDA DEL " + fecha;
        List<String> lineas = new ArrayList<>();
        lineas.add(cabecera);
        lineas.add("=".repeat(cabecera.length()));

        int totalVisitas = 0;
        for (Mascota mascota : mascotasOrdenadas) {
            for (Visita visita : mascota.getVisitas()) {
                if (fecha.equals(visita.getFecha())) {
                    String motivo = visita.getMotivo() == null ? "Sin motivo" : visita.getMotivo();
                    lineas.add(mascota.getNombre() + " - " + motivo);
                    totalVisitas++;
                }
            }
        }

        if (totalVisitas == 0) {
            lineas.add("No hay visitas para esta fecha.");
        }
        lineas.add("");
        lineas.add("Total de visitas: " + totalVisitas);

        Files.write(destino, lineas, StandardCharsets.UTF_8);
    }
}
