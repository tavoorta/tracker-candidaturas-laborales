package com.example.tracker.datos.modelo;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Empresa a la que se envían candidaturas (tabla EMPRESA). */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "EMPRESA")
public class Empresa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "EmpresaId", nullable = false)
    private Long empresaId;

    @Column(name = "Nombre", nullable = false)
    private String nombre;

    @Column(name = "Sector")
    private String sector;

    @Column(name = "Web")
    private String web;

    @Column(name = "Ubicacion")
    private String ubicacion;

    @Column(name = "LinkedIn")
    private String linkedIn;

    @Column(name = "Notas")
    private String notas;

    @Column(name = "FechaRegistro", nullable = false)
    private LocalDate fechaRegistro;

    @Column(name = "Active", nullable = false)
    private boolean active = true;

    @OneToMany(mappedBy = "empresa")
    private List<Oferta> ofertas = new ArrayList<>();

    @OneToMany(mappedBy = "empresaActual")
    private List<Contacto> contactos = new ArrayList<>();
}
