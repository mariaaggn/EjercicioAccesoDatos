package org.example.services;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.example.models.MascotaJson;
import org.example.models.VisitaJson;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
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

    /**
     * H2. Genera un fichero de texto con la agenda de un día
     *
     * @param mascotas   lista de mascotas con sus visitas
     * @param fecha      día de la agenda
     * @param rutaSalida ruta del fichero de texto que se genera
     */
    public void generarAgenda(List<MascotaJson> mascotas, LocalDate fecha, String rutaSalida) {
        List<MascotaJson> ordenadas = new ArrayList<>(mascotas);
        ordenadas.sort(Comparator.comparing(MascotaJson::getNombre));

        List<String> lineas = new ArrayList<>();
        for (MascotaJson mascota : ordenadas) {
            for (VisitaJson visita : mascota.getVisitas()) {
                if (fecha.equals(visita.getFecha())) {
                    lineas.add(mascota.getNombre() + " - " + visita.getMotivo());
                }
            }
        }

        try (BufferedWriter bw = Files.newBufferedWriter(
                Paths.get(rutaSalida), StandardCharsets.UTF_8)) {
            bw.write("AGENDA DEL " + fecha);
            bw.newLine();
            bw.write("=====================");
            bw.newLine();

            if (lineas.isEmpty()) {
                bw.write("No hay visitas para este día.");
                bw.newLine();
            } else {
                for (String linea : lineas) {
                    bw.write(linea);
                    bw.newLine();
                }
            }

            bw.newLine();
            bw.write("Total de visitas: " + lineas.size());
            bw.newLine();
        } catch (IOException e) {
            System.err.println("Error al escribir la agenda: " + e.getMessage());
        }
    }
}
