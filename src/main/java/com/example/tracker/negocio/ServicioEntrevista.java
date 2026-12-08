package com.example.tracker.negocio;

import com.example.tracker.datos.DAO.DAO;
import com.example.tracker.datos.modelo.Entrevista;
import com.example.tracker.datos.modelo.Oferta;
import lombok.RequiredArgsConstructor;
import org.hibernate.SessionFactory;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Lógica de negocio de las entrevistas. No sabe de dónde vienen los datos, eso lo resuelve
 * {@link DAO}; el servicio abre y cierra la transacción en la que trabaja el DAO.
 */
@RequiredArgsConstructor
public class ServicioEntrevista {

    private final DAO<Entrevista> repository;
    private final DAO<Oferta> ofertaRepository;
    private final SessionFactory sessionFactory;

    /**
     * Valida la entrevista y la guarda: si no tiene id la crea, si tiene id la actualiza.
     *
     * @param entrevista entrevista con los datos del formulario
     * @throws RuntimeException si falta un campo obligatorio
     */
    public void guardarEntrevista(Entrevista entrevista) {
        if (entrevista.getOferta() == null) {
            throw new RuntimeException("La candidatura es obligatoria.");
        }
        if (entrevista.getFecha() == null) {
            throw new RuntimeException("La fecha de la entrevista es obligatoria.");
        }
        if (entrevista.getTipo() == null) {
            throw new RuntimeException("El tipo de entrevista es obligatorio.");
        }
        if (entrevista.getResultado() == null) {
            throw new RuntimeException("El resultado de la entrevista es obligatorio.");
        }

        sessionFactory.getCurrentSession().beginTransaction();
        if (entrevista.getEntrevistaId() == null) {
            repository.save(entrevista);
        } else {
            repository.update(entrevista);
        }
        sessionFactory.getCurrentSession().getTransaction().commit();
    }

    /**
     * @param oferta candidatura de la que se quieren las entrevistas
     * @return las entrevistas de esa candidatura
     */
    public List<Entrevista> listarEntrevistasPorOferta(Oferta oferta) {
        List<Entrevista> entrevistasDeOferta = new ArrayList<>();
        sessionFactory.getCurrentSession().beginTransaction();
        Oferta guardada = ofertaRepository.findById(oferta.getOfertaId()).orElse(null);
        if (guardada != null) {
            for (Entrevista entrevista : guardada.getEntrevistas()) {
                if (entrevista.isActive()) {
                    entrevistasDeOferta.add(entrevista);
                }
            }
        }
        sessionFactory.getCurrentSession().getTransaction().commit();
        return entrevistasDeOferta;
    }

    /**
     * @param cantidad cuántas entrevistas devolver como máximo
     * @return las entrevistas de hoy en adelante, la más cercana primero
     */
    public List<Entrevista> listarProximasEntrevistas(int cantidad) {
        LocalDate hoy = LocalDate.now();
        return listarEntrevistas().stream()
                .filter(e -> !e.getFecha().isBefore(hoy))
                .sorted((a, b) -> a.getFecha().compareTo(b.getFecha()))
                .limit(cantidad)
                .toList();
    }

    /**
     * Borra una entrevista (borrado lógico: queda en la base de datos con Active = 0).
     *
     * @param entrevista entrevista a borrar
     */
    public void borrarEntrevista(Entrevista entrevista) {
        sessionFactory.getCurrentSession().beginTransaction();
        repository.deleteById(entrevista.getEntrevistaId());
        sessionFactory.getCurrentSession().getTransaction().commit();
    }

    /** Lee todas las entrevistas activas en su propia transacción. */
    private List<Entrevista> listarEntrevistas() {
        List<Entrevista> entrevistas;
        sessionFactory.getCurrentSession().beginTransaction();
        entrevistas = repository.findAll();
        sessionFactory.getCurrentSession().getTransaction().commit();
        return entrevistas;
    }
}
