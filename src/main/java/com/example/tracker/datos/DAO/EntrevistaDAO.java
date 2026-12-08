package com.example.tracker.datos.DAO;

import com.example.tracker.datos.modelo.Entrevista;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

/**
 * Acceso a la tabla ENTREVISTA con Hibernate. Usa la sesión de la transacción que abre el servicio.
 */
public class EntrevistaDAO implements DAO<Entrevista> {

    private SessionFactory sessionFactory;

    /**
     * @param sessionFactory fábrica de sesiones de Hibernate
     */
    public EntrevistaDAO(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public Optional<Entrevista> findById(Long id) {
        Entrevista entrevista = sessionFactory.getCurrentSession().find(Entrevista.class, id);
        if (entrevista == null || !entrevista.isActive()) {
            return Optional.empty();
        }
        return Optional.of(entrevista);
    }

    @Override
    public List<Entrevista> findAll() {
        return sessionFactory.getCurrentSession()
                .createQuery("from Entrevista e where e.active = true", Entrevista.class)
                .list();
    }

    @Override
    public Entrevista save(Entrevista entity) {
        sessionFactory.getCurrentSession().persist(entity);
        return entity;
    }

    @Override
    public void update(Entrevista entity) {
        sessionFactory.getCurrentSession().merge(entity);
    }

    @Override
    public void deleteById(Long id) {
        Entrevista entrevista = sessionFactory.getCurrentSession().find(Entrevista.class, id);
        if (entrevista != null) {
            entrevista.setActive(false);
        }
    }
}
