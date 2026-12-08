package com.example.tracker.datos.DAO;

import com.example.tracker.datos.modelo.Nota;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

/**
 * Acceso a la tabla NOTA con Hibernate. Usa la sesión de la transacción que abre el servicio.
 */
public class NotaDAO implements DAO<Nota> {

    private SessionFactory sessionFactory;

    /**
     * @param sessionFactory fábrica de sesiones de Hibernate
     */
    public NotaDAO(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public Optional<Nota> findById(Long id) {
        Nota nota = sessionFactory.getCurrentSession().find(Nota.class, id);
        if (nota == null || !nota.isActive()) {
            return Optional.empty();
        }
        return Optional.of(nota);
    }

    @Override
    public List<Nota> findAll() {
        return sessionFactory.getCurrentSession()
                .createQuery("from Nota n where n.active = true", Nota.class)
                .list();
    }

    @Override
    public Nota save(Nota entity) {
        sessionFactory.getCurrentSession().persist(entity);
        return entity;
    }

    @Override
    public void update(Nota entity) {
        sessionFactory.getCurrentSession().merge(entity);
    }

    @Override
    public void deleteById(Long id) {
        Nota nota = sessionFactory.getCurrentSession().find(Nota.class, id);
        if (nota != null) {
            nota.setActive(false);
        }
    }
}
