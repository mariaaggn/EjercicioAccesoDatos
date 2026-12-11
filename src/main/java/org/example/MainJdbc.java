package org.example;

import org.example.data.DataSourceFactory;
import org.example.data.MascotaJdbcDAO;
import org.example.data.VisitaJdbcDAO;
import org.example.models.MascotaJdbc;
import org.example.models.MascotaJson;
import org.example.services.FicherosService;
import org.example.services.JdbcService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class MainJdbc {

    public static void main(String[] args) {
        FicherosService ficherosService = new FicherosService();
        List<MascotaJson> mascotas = ficherosService.leerMascotas("mascotas.json");

        var mascotaDAO = new MascotaJdbcDAO(DataSourceFactory.getDataSource());
        var visitaDAO = new VisitaJdbcDAO(DataSourceFactory.getDataSource());
        JdbcService jdbcService = new JdbcService(DataSourceFactory.getDataSource(), mascotaDAO, visitaDAO);

        System.out.println("=== H3 importarMascotas ===");
        System.out.println("Primera vez: " + jdbcService.importarMascotas(mascotas) + " mascotas insertadas");
        System.out.println("Segunda vez: " + jdbcService.importarMascotas(mascotas) + " mascotas insertadas");

        mascotaDAO.findAll().forEach(System.out::println);
        visitaDAO.findAll().forEach(System.out::println);

        System.out.println("=== H4 registrarVisita ===");
        jdbcService.registrarVisita(1L, LocalDate.of(2025, 2, 10), "Revisión", new BigDecimal("25.00"));
        jdbcService.registrarVisita(999L, LocalDate.of(2025, 2, 10), "Revisión", new BigDecimal("25.00"));

        mascotaDAO.findAll().forEach(System.out::println);
        visitaDAO.findAll().forEach(System.out::println);

        System.out.println("=== H5 facturacionPorMascota ===");
        Map<MascotaJdbc, BigDecimal> facturacion = jdbcService.facturacionPorMascota();
        for (MascotaJdbc mascota : facturacion.keySet()) {
            System.out.println(mascota.getNombre() + " (" + mascota.getNombreDueno() + "): " + facturacion.get(mascota));
        }
    }
}
