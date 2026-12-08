package com.example.tracker.negocio;

import com.example.tracker.datos.DAO.DAO;
import com.example.tracker.datos.enums.TipoActividad;
import com.example.tracker.datos.modelo.Contacto;
import com.example.tracker.datos.modelo.Empresa;
import lombok.RequiredArgsConstructor;
import org.hibernate.SessionFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Lógica de negocio de los contactos profesionales. No sabe de dónde vienen los datos, eso lo
 * resuelve {@link DAO}; el servicio abre y cierra la transacción en la que trabaja el DAO.
 */
@RequiredArgsConstructor
public class ServicioContacto {

    private final DAO<Contacto> repository;
    private final DAO<Empresa> empresaRepository;
    private final SessionFactory sessionFactory;
    private final ServicioActividad servicioActividad;

    /**
     * Valida el contacto, lo crea y lo deja en la actividad reciente.
     *
     * @param contacto contacto con los datos del formulario
     * @throws RuntimeException si falta un campo obligatorio o el correo no es válido
     */
    public void guardarContacto(Contacto contacto) {
        if (contacto.getNombre() == null || contacto.getNombre().isBlank()) {
            throw new RuntimeException("El nombre es obligatorio.");
        }
        if (contacto.getEmail() == null || !contacto.getEmail().contains("@")) {
            throw new RuntimeException("El correo electrónico no es válido.");
        }
        if (contacto.getEmpresaActual() == null) {
            throw new RuntimeException("La empresa es obligatoria.");
        }
        if (contacto.getFechaContacto() == null) {
            throw new RuntimeException("La fecha de contacto es obligatoria.");
        }

        contacto.setNombre(contacto.getNombre().trim());
        contacto.setEmail(contacto.getEmail().trim());
        sessionFactory.getCurrentSession().beginTransaction();
        repository.save(contacto);
        sessionFactory.getCurrentSession().getTransaction().commit();

        servicioActividad.guardarActividad(TipoActividad.CONTACTO, null,
                "Nuevo contacto agregado en " + contacto.getEmpresaActual().getNombre() + ": " + contacto.getNombre(), null);
    }

    /**
     * @param empresa empresa de la que se quieren los contactos
     * @return los contactos de esa empresa
     */
    public List<Contacto> listarContactosPorEmpresa(Empresa empresa) {
        List<Contacto> contactosDeEmpresa = new ArrayList<>();
        sessionFactory.getCurrentSession().beginTransaction();
        Empresa guardada = empresaRepository.findById(empresa.getEmpresaId()).orElse(null);
        if (guardada != null) {
            for (Contacto contacto : guardada.getContactos()) {
                if (contacto.isActive()) {
                    contactosDeEmpresa.add(contacto);
                }
            }
        }
        sessionFactory.getCurrentSession().getTransaction().commit();
        return contactosDeEmpresa;
    }

    /**
     * Marca como borrados los contactos de una empresa, recorriendo su relación. Se llama
     * dentro de una transacción ya abierta y con la empresa cargada en ella (no hace commit:
     * lo hace quien abrió la transacción).
     *
     * @param empresa empresa cargada en la transacción abierta
     */
    public void borrarContactosDeEmpresa(Empresa empresa) {
        for (Contacto contacto : empresa.getContactos()) {
            repository.deleteById(contacto.getContactoId());
        }
    }
}
