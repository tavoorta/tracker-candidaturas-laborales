package com.example.tracker.negocio;

import com.example.tracker.datos.DAO.DAO;
import com.example.tracker.datos.modelo.Contacto;
import com.example.tracker.datos.modelo.Empresa;
import com.example.tracker.datos.modelo.Oferta;
import lombok.RequiredArgsConstructor;
import org.hibernate.SessionFactory;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Lógica de negocio de las empresas. No sabe de dónde vienen los datos, eso lo resuelve
 * {@link DAO}; el servicio abre y cierra la transacción en la que trabaja el DAO.
 */
@RequiredArgsConstructor
public class ServicioEmpresa {

    private final DAO<Empresa> repository;
    private final ServicioOferta servicioOferta;
    private final ServicioContacto servicioContacto;
    private final SessionFactory sessionFactory;

    /**
     * @param texto texto a buscar en el nombre, la ubicación o el sector, o {@code null}
     * @return las empresas que lo contienen, en orden alfabético
     */
    public List<Empresa> filtrarEmpresas(String texto) {
        String busqueda = texto == null ? "" : texto.trim().toLowerCase();

        return listarEmpresas().stream()
                .filter(e -> busqueda.isEmpty()
                        || e.getNombre().toLowerCase().contains(busqueda)
                        || (e.getUbicacion() != null && e.getUbicacion().toLowerCase().contains(busqueda))
                        || (e.getSector() != null && e.getSector().toLowerCase().contains(busqueda)))
                .sorted((a, b) -> a.getNombre().compareToIgnoreCase(b.getNombre()))
                .toList();
    }

    /**
     * Ordena las empresas por el campo indicado.
     *
     * @param empresas   empresas a ordenar (no se modifica la lista recibida)
     * @param campo      "nombre", "ubicacion", "candidaturas" o "contactos"
     * @param ascendente {@code true} de menor a mayor, {@code false} al revés
     * @return una lista nueva con las empresas ordenadas
     */
    public List<Empresa> ordenarEmpresas(List<Empresa> empresas, String campo, boolean ascendente) {
        List<Empresa> ordenadas = new ArrayList<>(empresas);

        switch (campo) {
            case "nombre" -> ordenadas.sort((a, b) -> a.getNombre().compareToIgnoreCase(b.getNombre()));
            case "ubicacion" -> ordenadas.sort((a, b) -> vacioSiEsNulo(a.getUbicacion()).compareToIgnoreCase(vacioSiEsNulo(b.getUbicacion())));
            case "candidaturas" -> ordenadas.sort((a, b) -> Integer.compare(contarOfertasDeEmpresa(a), contarOfertasDeEmpresa(b)));
            case "contactos" -> ordenadas.sort((a, b) -> Integer.compare(contarContactosDeEmpresa(a), contarContactosDeEmpresa(b)));
        }

        if (!ascendente) {
            Collections.reverse(ordenadas);
        }
        return ordenadas;
    }

    private String vacioSiEsNulo(String texto) {
        return texto == null ? "" : texto;
    }

    /**
     * @return los nombres de todas las empresas en orden alfabético
     */
    public List<String> listarNombresEmpresas() {
        return listarEmpresas().stream()
                .map(Empresa::getNombre)
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }

    /**
     * @param nombre nombre de la empresa (ignora mayúsculas/minúsculas)
     * @return la empresa con ese nombre, o {@code null} si no existe
     */
    public Empresa buscarEmpresaPorNombre(String nombre) {
        for (Empresa empresa : listarEmpresas()) {
            if (empresa.getNombre().equalsIgnoreCase(nombre)) {
                return empresa;
            }
        }
        return null;
    }

    /** Lee todas las empresas activas en su propia transacción. */
    private List<Empresa> listarEmpresas() {
        List<Empresa> empresas;
        sessionFactory.getCurrentSession().beginTransaction();
        empresas = repository.findAll();
        sessionFactory.getCurrentSession().getTransaction().commit();
        return empresas;
    }

    /**
     * @param empresa empresa a consultar
     * @return cuántas candidaturas tiene la empresa
     */
    public int contarOfertasDeEmpresa(Empresa empresa) {
        int total = 0;
        sessionFactory.getCurrentSession().beginTransaction();
        Empresa guardada = repository.findById(empresa.getEmpresaId()).orElse(null);
        if (guardada != null) {
            for (Oferta oferta : guardada.getOfertas()) {
                if (oferta.isActive()) {
                    total++;
                }
            }
        }
        sessionFactory.getCurrentSession().getTransaction().commit();
        return total;
    }

    /**
     * @param empresa empresa a consultar
     * @return cuántos contactos tiene la empresa
     */
    public int contarContactosDeEmpresa(Empresa empresa) {
        int total = 0;
        sessionFactory.getCurrentSession().beginTransaction();
        Empresa guardada = repository.findById(empresa.getEmpresaId()).orElse(null);
        if (guardada != null) {
            for (Contacto contacto : guardada.getContactos()) {
                if (contacto.isActive()) {
                    total++;
                }
            }
        }
        sessionFactory.getCurrentSession().getTransaction().commit();
        return total;
    }

    /**
     * Valida la empresa y la guarda: si no tiene id la crea (con la fecha de hoy como
     * fecha de registro), si tiene id la actualiza.
     *
     * @param empresa empresa con los datos del formulario
     * @throws RuntimeException si falta el nombre o ya existe otra empresa con ese nombre
     */
    public void guardarEmpresa(Empresa empresa) {
        if (empresa.getNombre() == null || empresa.getNombre().isBlank()) {
            throw new RuntimeException("El nombre es obligatorio.");
        }

        Empresa mismoNombre = buscarEmpresaPorNombre(empresa.getNombre().trim());
        if (mismoNombre != null && !mismoNombre.getEmpresaId().equals(empresa.getEmpresaId())) {
            throw new RuntimeException("Ya existe una empresa con el nombre " + mismoNombre.getNombre() + ".");
        }

        empresa.setNombre(empresa.getNombre().trim());
        sessionFactory.getCurrentSession().beginTransaction();
        if (empresa.getEmpresaId() == null) {
            empresa.setFechaRegistro(LocalDate.now());
            repository.save(empresa);
        } else {
            repository.update(empresa);
        }
        sessionFactory.getCurrentSession().getTransaction().commit();
    }

    /**
     * Borra una empresa junto con sus contactos y sus candidaturas (y las entrevistas y notas de cada una)
     * en una sola transacción: o se borra todo, o no se borra nada (borrado lógico).
     *
     * @param empresa empresa a borrar
     * @throws RuntimeException si no se indica la empresa, no tiene id o falla el borrado
     */
    public void borrarEmpresa(Empresa empresa) {
        if (empresa == null || empresa.getEmpresaId() == null) {
            throw new RuntimeException("Debe indicar la empresa a borrar.");
        }

        sessionFactory.getCurrentSession().beginTransaction();
        Empresa guardada = repository.findById(empresa.getEmpresaId()).orElse(null);
        if (guardada != null) {
            for (Oferta oferta : guardada.getOfertas()) {
                if (oferta.isActive()) {
                    servicioOferta.borrarOfertaConDependencias(oferta);
                }
            }
            servicioContacto.borrarContactosDeEmpresa(guardada);
            repository.deleteById(guardada.getEmpresaId());
        }
        sessionFactory.getCurrentSession().getTransaction().commit();
    }
}
