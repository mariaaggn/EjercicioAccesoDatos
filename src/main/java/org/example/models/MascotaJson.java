package org.example.models;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Mascota tal y como viene en el fichero JSON (sin id).
 * Los datos del dueño se guardan en la propia mascota.
 */
public class MascotaJson {

    private String nombre;
    private String especie;
    private LocalDate fechaNacimiento;
    private String nombreDueno;
    private String telefonoDueno;
    private List<VisitaJson> visitas = new ArrayList<>();

    public MascotaJson() {
    }


    public MascotaJson(String nombre, String especie, LocalDate fechaNacimiento,
                       String nombreDueno, String telefonoDueno, List<VisitaJson> visitas) {
        this.nombre = nombre;
        this.especie = especie;
        this.fechaNacimiento = fechaNacimiento;
        this.nombreDueno = nombreDueno;
        this.telefonoDueno = telefonoDueno;
        this.visitas = visitas;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEspecie() {
        return especie;
    }

    public void setEspecie(String especie) {
        this.especie = especie;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getNombreDueno() {
        return nombreDueno;
    }

    public void setNombreDueno(String nombreDueno) {
        this.nombreDueno = nombreDueno;
    }

    public String getTelefonoDueno() {
        return telefonoDueno;
    }

    public void setTelefonoDueno(String telefonoDueno) {
        this.telefonoDueno = telefonoDueno;
    }

    public List<VisitaJson> getVisitas() {
        return visitas;
    }

    public void setVisitas(List<VisitaJson> visitas) {
        this.visitas = visitas;
    }

    @Override
    public String toString() {
        return "MascotaJson{" +
                "nombre='" + nombre + '\'' +
                ", especie='" + especie + '\'' +
                ", fechaNacimiento=" + fechaNacimiento +
                ", nombreDueno='" + nombreDueno + '\'' +
                ", telefonoDueno='" + telefonoDueno + '\'' +
                ", visitas=" + visitas +
                '}';
    }
}
