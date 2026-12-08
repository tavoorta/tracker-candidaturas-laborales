package com.example.tracker.datos.DAO;

import com.example.tracker.datos.modelo.Oferta;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

/**
 * Acceso a la tabla OFERTA (con los datos de su empresa) con Hibernate. Usa la sesión de la transacción que abre el servicio.
 */
public class OfertaDAO implements DAO<Oferta> {

    private SessionFactory sessionFactory;

    /**
     * @param sessionFactory fábrica de sesiones de Hibernate
     */
    public OfertaDAO(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public Optional<Oferta> findById(Long id) {
        Oferta oferta = sessionFactory.getCurrentSession().find(Oferta.class, id);
        if (oferta == null || !oferta.isActive()) {
            return Optional.empty();
        }
        return Optional.of(oferta);
    }

    @Override
    public List<Oferta> findAll() {
        return sessionFactory.getCurrentSession()
                .createQuery("from Oferta o where o.active = true", Oferta.class)
                .list();
    }

    @Override
    public Oferta save(Oferta entity) {
        sessionFactory.getCurrentSession().persist(entity);
        return entity;
    }

    @Override
    public void update(Oferta entity) {
        sessionFactory.getCurrentSession().merge(entity);
    }

    @Override
    public void deleteById(Long id) {
        Oferta oferta = sessionFactory.getCurrentSession().find(Oferta.class, id);
        if (oferta != null) {
            oferta.setActive(false);
        }
    }

    /**
     * Indica si la tabla no tiene ningún registro, ni activo ni borrado. Se usa para
     * cargar los CSV solo la primera vez.
     *
     * @return {@code true} si la tabla está vacía
     */
    public boolean tablaVacia() {
        Long total = sessionFactory.getCurrentSession()
                .createQuery("select count(o) from Oferta o", Long.class)
                .getSingleResult();
        return total == 0;
    }
}
