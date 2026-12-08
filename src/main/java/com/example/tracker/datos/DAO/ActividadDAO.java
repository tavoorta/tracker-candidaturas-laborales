package com.example.tracker.datos.DAO;

import com.example.tracker.datos.modelo.Actividad;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

/**
 * Acceso a la tabla ACTIVIDAD con Hibernate. Usa la sesión de la transacción que abre el servicio.
 */
public class ActividadDAO implements DAO<Actividad> {

    private SessionFactory sessionFactory;

    /**
     * @param sessionFactory fábrica de sesiones de Hibernate
     */
    public ActividadDAO(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public Optional<Actividad> findById(Long id) {
        Actividad actividad = sessionFactory.getCurrentSession().find(Actividad.class, id);
        if (actividad == null || !actividad.isActive()) {
            return Optional.empty();
        }
        return Optional.of(actividad);
    }

    @Override
    public List<Actividad> findAll() {
        return sessionFactory.getCurrentSession()
                .createQuery("from Actividad a where a.active = true", Actividad.class)
                .list();
    }

    @Override
    public Actividad save(Actividad entity) {
        sessionFactory.getCurrentSession().persist(entity);
        return entity;
    }

    @Override
    public void update(Actividad entity) {
        sessionFactory.getCurrentSession().merge(entity);
    }

    @Override
    public void deleteById(Long id) {
        Actividad actividad = sessionFactory.getCurrentSession().find(Actividad.class, id);
        if (actividad != null) {
            actividad.setActive(false);
        }
    }
}
