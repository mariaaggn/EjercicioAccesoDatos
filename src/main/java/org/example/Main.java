package org.example;

import org.example.models.MascotaJson;
import org.example.services.FicherosService;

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
    }
}
