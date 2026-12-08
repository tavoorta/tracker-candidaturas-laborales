package com.example.tracker.datos.modelo;

import com.example.tracker.datos.enums.Estado;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Candidatura a una oferta de empleo (tabla OFERTA). */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "OFERTA")
public class Oferta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "OfertaId", nullable = false)
    private Long ofertaId;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "EmpresaId", nullable = false)
    private Empresa empresa;

    @Column(name = "Titulo", nullable = false)
    private String titulo;

    @Column(name = "Descripcion")
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(name = "Estado", nullable = false)
    private Estado estado;

    @Column(name = "FechaPostulacion", nullable = false)
    private LocalDate fechaPostulacion;

    @Column(name = "Enlace")
    private String enlace;

    @Column(name = "Salario")
    private double salario;

    @Column(name = "Active", nullable = false)
    private boolean active = true;

    @OneToMany(mappedBy = "oferta")
    private List<Entrevista> entrevistas = new ArrayList<>();

    @OneToMany(mappedBy = "oferta")
    private List<Nota> notas = new ArrayList<>();

    @OneToMany(mappedBy = "oferta")
    private List<Actividad> actividades = new ArrayList<>();
}
