package com.example.tracker.datos.DAO;

import com.example.tracker.datos.modelo.Contacto;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

/**
 * Acceso a la tabla CONTACTO con Hibernate. Usa la sesión de la transacción que abre el servicio.
 */
public class ContactoDAO implements DAO<Contacto> {

    private SessionFactory sessionFactory;

    /**
     * @param sessionFactory fábrica de sesiones de Hibernate
     */
    public ContactoDAO(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public Optional<Contacto> findById(Long id) {
        Contacto contacto = sessionFactory.getCurrentSession().find(Contacto.class, id);
        if (contacto == null || !contacto.isActive()) {
            return Optional.empty();
        }
        return Optional.of(contacto);
    }

    @Override
    public List<Contacto> findAll() {
        return sessionFactory.getCurrentSession()
                .createQuery("from Contacto c where c.active = true", Contacto.class)
                .list();
    }

    @Override
    public Contacto save(Contacto entity) {
        sessionFactory.getCurrentSession().persist(entity);
        return entity;
    }

    @Override
    public void update(Contacto entity) {
        sessionFactory.getCurrentSession().merge(entity);
    }

    @Override
    public void deleteById(Long id) {
        Contacto contacto = sessionFactory.getCurrentSession().find(Contacto.class, id);
        if (contacto != null) {
            contacto.setActive(false);
        }
    }

    /**
     * Indica si la tabla no tiene ningún registro, ni activo ni borrado. Se usa para
     * cargar el CSV solo la primera vez.
     *
     * @return {@code true} si la tabla está vacía
     */
    public boolean tablaVacia() {
        Long total = sessionFactory.getCurrentSession()
                .createQuery("select count(c) from Contacto c", Long.class)
                .getSingleResult();
        return total == 0;
    }
}
