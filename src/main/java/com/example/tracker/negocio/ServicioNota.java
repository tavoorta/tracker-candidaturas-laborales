package com.example.tracker.negocio;

import com.example.tracker.datos.DAO.DAO;
import com.example.tracker.datos.modelo.Nota;
import com.example.tracker.datos.modelo.Oferta;
import lombok.RequiredArgsConstructor;
import org.hibernate.SessionFactory;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Lógica de negocio de las notas de seguimiento de una candidatura. No sabe de
 * dónde vienen los datos, eso lo resuelve {@link DAO}; el servicio abre y cierra la
 * transacción en la que trabaja el DAO.
 */
@RequiredArgsConstructor
public class ServicioNota {

    private final DAO<Nota> repository;
    private final DAO<Oferta> ofertaRepository;
    private final SessionFactory sessionFactory;

    /**
     * Crea una nota con la fecha de hoy para la candidatura indicada.
     *
     * @param oferta candidatura a la que pertenece la nota
     * @param texto  texto de la nota
     * @throws RuntimeException si la nota está vacía
     */
    public void guardarNota(Oferta oferta, String texto) {
        if (texto == null || texto.isBlank()) {
            throw new RuntimeException("La nota no puede estar vacía.");
        }

        Nota nota = new Nota();
        nota.setOferta(oferta);
        nota.setFecha(LocalDate.now());
        nota.setContenido(texto.trim());
        sessionFactory.getCurrentSession().beginTransaction();
        repository.save(nota);
        sessionFactory.getCurrentSession().getTransaction().commit();
    }

    /**
     * @param oferta candidatura de la que se quieren las notas
     * @return las notas de esa candidatura
     */
    public List<Nota> listarNotasPorOferta(Oferta oferta) {
        List<Nota> notasDeOferta = new ArrayList<>();
        sessionFactory.getCurrentSession().beginTransaction();
        Oferta guardada = ofertaRepository.findById(oferta.getOfertaId()).orElse(null);
        if (guardada != null) {
            for (Nota nota : guardada.getNotas()) {
                if (nota.isActive()) {
                    notasDeOferta.add(nota);
                }
            }
        }
        sessionFactory.getCurrentSession().getTransaction().commit();
        return notasDeOferta;
    }

    /**
     * Borra una nota (borrado lógico: queda en la base de datos con Active = 0).
     *
     * @param nota nota a borrar
     */
    public void borrarNota(Nota nota) {
        sessionFactory.getCurrentSession().beginTransaction();
        repository.deleteById(nota.getNotaId());
        sessionFactory.getCurrentSession().getTransaction().commit();
    }
}
