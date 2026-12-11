package org.example;

import org.example.models.MascotaJson;
import org.example.services.FicherosService;

import java.time.LocalDate;
import java.util.List;

/**
 * Clase principal: prueba los métodos de los servicios.
 */
public class Main {

    public static void main(String[] args) {
        FicherosService ficherosService = new FicherosService();

        System.out.println("H1");
        List<MascotaJson> mascotas = ficherosService.leerMascotas("mascotas.json");


        System.out.println("Mascotas leídas: " + mascotas.size());
        for (MascotaJson mascota : mascotas) {
            System.out.println("- " + mascota.getNombre());
        }

        System.out.println("H2");
        ficherosService.generarAgenda(mascotas, LocalDate.of(2025, 1, 10), "agenda_2025-01-10.txt");
        System.out.println("Generaao agenda_2025-01-10.txt");

        ficherosService.generarAgenda(mascotas, LocalDate.of(2025, 3, 1), "agenda_2025-03-01.txt");
        System.out.println("Generada agenda_2025-03-01.txt");
    }
}
