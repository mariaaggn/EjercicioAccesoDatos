package org.example.models;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Visita de una mascota tal y como viene en el fichero JSON.
 */
public class VisitaJson {

    private LocalDate fecha;
    private String motivo;
    private BigDecimal importe;


    public VisitaJson() {
    }

    public VisitaJson(LocalDate fecha, String motivo, BigDecimal importe) {
        this.fecha = fecha;
        this.motivo = motivo;
        this.importe = importe;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public BigDecimal getImporte() {
        return importe;
    }

    public void setImporte(BigDecimal importe) {
        this.importe = importe;
    }

    @Override
    public String toString() {
        return "VisitaJson{" +
                "fecha=" + fecha +
                ", motivo='" + motivo + '\'' +
                ", importe=" + importe +
                '}';
    }
}
