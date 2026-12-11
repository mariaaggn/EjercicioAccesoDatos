package org.example.models;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class VisitaJdbc {
    private Long id;
    private LocalDate fecha;
    private String motivo;
    private BigDecimal importe;
    private Long mascotaId;
}
