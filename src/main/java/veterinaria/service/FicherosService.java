package veterinaria.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import veterinaria.model.Mascota;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.ArrayList;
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
}
