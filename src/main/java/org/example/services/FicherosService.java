package org.example.services;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.example.models.MascotaJson;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class FicherosService {

    /**
     * H1. Carga las mascotas del fichero JSON en memoria.
     *
     * @param ruta ruta del fichero JSON
     * @return lista de mascotas leídas (vacía si hay algún error)
     */
    public List<MascotaJson> leerMascotas(String ruta) {
        Path path = Paths.get(ruta);
        List<MascotaJson> mascotas = new ArrayList<>();

        if (!Files.exists(path)) {
            System.err.println("Fichero no encontrado: " + path);
            return mascotas;
        }

        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());

        try {
            mascotas = mapper.readValue(path.toFile(), new TypeReference<List<MascotaJson>>() {});
        } catch (JsonParseException e) {
            System.err.println("El JSON está mal escrito: " + e.getMessage());
        } catch (JsonMappingException e) {
            System.err.println("El JSON no coincide con MascotaJson: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Error de E/S: " + e.getMessage());
        }

        return mascotas;
    }
}
