package com.example.tracker.datos.modelo;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

/** Nota de seguimiento de una candidatura (tabla NOTA). */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "NOTA")
public class Nota {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "NotaId", nullable = false)
    private Long notaId;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "OfertaId", nullable = false)
    private Oferta oferta;

    @Column(name = "Fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "Contenido", nullable = false)
    private String contenido;

    @Column(name = "Active", nullable = false)
    private boolean active = true;
}
