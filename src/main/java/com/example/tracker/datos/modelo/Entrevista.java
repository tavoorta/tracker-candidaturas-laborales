package com.example.tracker.datos.modelo;

import com.example.tracker.datos.enums.Estado;
import com.example.tracker.datos.enums.TipoEntrevista;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

/** Entrevista de una candidatura (tabla ENTREVISTA). */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "ENTREVISTA")
public class Entrevista {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "EntrevistaId", nullable = false)
    private Long entrevistaId;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "OfertaId", nullable = false)
    private Oferta oferta;

    @Column(name = "Fecha", nullable = false)
    private LocalDate fecha;

    @Enumerated(EnumType.STRING)
    @Column(name = "Tipo", nullable = false)
    private TipoEntrevista tipo;

    @Column(name = "Notas")
    private String notas;

    @Enumerated(EnumType.STRING)
    @Column(name = "Resultado")
    private Estado resultado;

    @Column(name = "Active", nullable = false)
    private boolean active = true;
}
