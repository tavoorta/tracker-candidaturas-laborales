package com.example.tracker.datos.DAO;

import com.example.tracker.datos.modelo.Empresa;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

/**
 * Acceso a la tabla EMPRESA con Hibernate. Usa la sesión de la transacción que abre el servicio.
 */
public class EmpresaDAO implements DAO<Empresa> {

    private SessionFactory sessionFactory;

    /**
     * @param sessionFactory fábrica de sesiones de Hibernate
     */
    public EmpresaDAO(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public Optional<Empresa> findById(Long id) {
        Empresa empresa = sessionFactory.getCurrentSession().find(Empresa.class, id);
        if (empresa == null || !empresa.isActive()) {
            return Optional.empty();
        }
        return Optional.of(empresa);
    }

    @Override
    public List<Empresa> findAll() {
        return sessionFactory.getCurrentSession()
                .createQuery("from Empresa e where e.active = true", Empresa.class)
                .list();
    }

    @Override
    public Empresa save(Empresa entity) {
        sessionFactory.getCurrentSession().persist(entity);
        return entity;
    }

    @Override
    public void update(Empresa entity) {
        sessionFactory.getCurrentSession().merge(entity);
    }

    @Override
    public void deleteById(Long id) {
        Empresa empresa = sessionFactory.getCurrentSession().find(Empresa.class, id);
        if (empresa != null) {
            empresa.setActive(false);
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
                .createQuery("select count(e) from Empresa e", Long.class)
                .getSingleResult();
        return total == 0;
    }
}
