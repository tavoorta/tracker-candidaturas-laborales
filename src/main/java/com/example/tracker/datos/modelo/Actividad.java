package com.example.tracker.datos.modelo;

import com.example.tracker.datos.enums.Estado;
import com.example.tracker.datos.enums.TipoActividad;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/** Evento de la actividad reciente del Dashboard (tabla ACTIVIDAD). */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "ACTIVIDAD")
public class Actividad {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ActividadId", nullable = false)
    private Long actividadId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "OfertaId")
    private Oferta oferta;

    @Enumerated(EnumType.STRING)
    @Column(name = "Tipo", nullable = false)
    private TipoActividad tipo;

    @Enumerated(EnumType.STRING)
    @Column(name = "Estado")
    private Estado estado;

    @Column(name = "Descripcion", nullable = false)
    private String descripcion;

    @Column(name = "Fecha", nullable = false)
    private LocalDateTime fecha;

    @Column(name = "Active", nullable = false)
    private boolean active = true;
}
