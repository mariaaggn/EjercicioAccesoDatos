package org.example.models;

import lombok.Data;

import java.time.LocalDate;

@Data
public class MascotaJdbc {
    private Long id;
    private String nombre;
    private String especie;
    private LocalDate fechaNacimiento;
    private String nombreDueno;
    private LocalDate ultimaVisita;
}
