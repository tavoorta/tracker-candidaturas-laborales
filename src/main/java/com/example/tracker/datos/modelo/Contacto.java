package com.example.tracker.datos.modelo;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

/** Contacto profesional de una empresa (tabla CONTACTO). */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "CONTACTO")
public class Contacto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ContactoId", nullable = false)
    private Long contactoId;

    @Column(name = "Nombre", nullable = false)
    private String nombre;

    @Column(name = "Email", nullable = false)
    private String email;

    @Column(name = "Telefono")
    private String telefono;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "EmpresaId", nullable = false)
    private Empresa empresaActual;

    @Column(name = "Puesto")
    private String puesto;

    @Column(name = "FechaContacto", nullable = false)
    private LocalDate fechaContacto;

    @Column(name = "Notas")
    private String notas;

    @Column(name = "Active", nullable = false)
    private boolean active = true;
}
