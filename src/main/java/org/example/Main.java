package org.example;

import org.example.models.Mascota;
import org.example.models.MascotaJson;
import org.example.models.Visita;
import org.example.repositories.MascotaRepository;
import org.example.repositories.VisitaRepository;
import org.example.services.FicherosService;
import org.example.services.HibernateService;

import java.math.BigDecimal;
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

        MascotaRepository repoMascota = new MascotaRepository(SessionFactoryProvider.getSessionFactory());
        VisitaRepository repoVisita = new VisitaRepository(SessionFactoryProvider.getSessionFactory());
        HibernateService hibernateService = new HibernateService(
                SessionFactoryProvider.getSessionFactory(),
                repoMascota,
                repoVisita
        );

        System.out.println("=== H6 guardarMascotaConVisitas ===");
        Mascota mascota = new Mascota();
        mascota.setNombre("Luna");
        mascota.setEspecie("Perro");
        mascota.setFechaNacimiento(LocalDate.of(2019, 4, 12));
        mascota.setNombreDueno("Marta Ruiz");

        Visita visita = new Visita();
        visita.setFecha(LocalDate.of(2025, 1, 10));
        visita.setMotivo("Vacunación");
        visita.setImporte(new BigDecimal("35.50"));
        mascota.addVisita(visita);

        System.out.println(hibernateService.guardarMascotaConVisitas(mascota));

        System.out.println("=== H7 buscarFichaCompleta ===");
        Mascota ficha = hibernateService.buscarFichaCompleta(1);
        System.out.println(ficha);
        ficha.getVisitas().forEach(System.out::println);

        System.out.println("=== H8 moverVisita ===");
        Mascota coco = new Mascota();
        coco.setNombre("Coco");
        coco.setEspecie("Gato");
        System.out.println(hibernateService.guardarMascotaConVisitas(coco));

        System.out.println(hibernateService.moverVisita(1, 2));

        Mascota fichaLuna = hibernateService.buscarFichaCompleta(1);
        System.out.println(fichaLuna);
        fichaLuna.getVisitas().forEach(System.out::println);

        Mascota fichaCoco = hibernateService.buscarFichaCompleta(2);
        System.out.println(fichaCoco);
        fichaCoco.getVisitas().forEach(System.out::println);

        System.out.println("=== H9 visitasCaras ===");
        List<Visita> caras = hibernateService.visitasCaras(new BigDecimal("20.00"));
        for (Visita v : caras) {
            System.out.println(v.getFecha() + " - " + v.getMotivo() + " - " + v.getImporte()
                    + " - " + v.getMascota().getNombre() + " - " + v.getMascota().getNombreDueno());
        }
    }
}
