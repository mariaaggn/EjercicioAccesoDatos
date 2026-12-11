package org.example;

import org.example.data.DataSourceFactory;
import org.example.data.MascotaJdbcDAO;
import org.example.data.VisitaJdbcDAO;
import org.example.models.MascotaJson;
import org.example.services.FicherosService;
import org.example.services.JdbcService;

import java.util.List;

public class MainJdbc {

    public static void main(String[] args) {
        FicherosService ficherosService = new FicherosService();
        List<MascotaJson> mascotas = ficherosService.leerMascotas("mascotas.json");

        var mascotaDAO = new MascotaJdbcDAO(DataSourceFactory.getDataSource());
        var visitaDAO = new VisitaJdbcDAO(DataSourceFactory.getDataSource());
        JdbcService jdbcService = new JdbcService(mascotaDAO, visitaDAO);

        System.out.println("=== H3 importarMascotas ===");
        System.out.println("Primera vez: " + jdbcService.importarMascotas(mascotas) + " mascotas insertadas");
        System.out.println("Segunda vez: " + jdbcService.importarMascotas(mascotas) + " mascotas insertadas");

        mascotaDAO.findAll().forEach(System.out::println);
        visitaDAO.findAll().forEach(System.out::println);
    }
}
