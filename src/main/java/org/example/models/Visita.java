package org.example.models;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "visita")
public class Visita {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "motivo", length = 100)
    private String motivo;

    @Column(name = "importe", precision = 8, scale = 2, nullable = false)
    private BigDecimal importe;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "mascota_id", nullable = false)
    @EqualsAndHashCode.Exclude
    private Mascota mascota;

    @Override
    public String toString() {
        return "Visita{" +
                "id=" + id +
                ", fecha=" + fecha +
                ", motivo='" + motivo + '\'' +
                ", importe=" + importe +
                ", mascota=" + mascota.getNombre() +
                '}';
    }
}
