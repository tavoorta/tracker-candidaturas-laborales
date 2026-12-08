package com.example.tracker.negocio;

import com.example.tracker.datos.DAO.DAO;
import com.example.tracker.datos.enums.TipoActividad;
import com.example.tracker.datos.modelo.Contacto;
import com.example.tracker.datos.modelo.Empresa;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServicioContactoTest {

    @Mock
    private DAO<Contacto> contactoDAO;
    @Mock
    private DAO<Empresa> empresaDAO;
    @Mock
    private SessionFactory sessionFactory;
    @Mock
    private Session session;
    @Mock
    private Transaction transaccion;
    @Mock
    private ServicioActividad servicioActividad;

    private ServicioContacto servicio;

    @BeforeEach
    void setUp() {
        servicio = new ServicioContacto(contactoDAO, empresaDAO, sessionFactory, servicioActividad);
    }

    /** Simula la sesión y la transacción de Hibernate. */
    private void simularTransaccion() {
        when(sessionFactory.getCurrentSession()).thenReturn(session);
        when(session.getTransaction()).thenReturn(transaccion);
    }

    private Empresa crearEmpresa(Long id, String nombre) {
        Empresa empresa = new Empresa();
        empresa.setEmpresaId(id);
        empresa.setNombre(nombre);
        return empresa;
    }

    private Contacto crearContacto(Long id, String nombre, String email, Empresa empresa) {
        return new Contacto(id, nombre, email, "600123456", empresa, "Técnica de selección",
                LocalDate.now(), "", true);
    }

    @Test
    void guardarSinNombreLanzaExcepcion() {
        Contacto contacto = crearContacto(null, "", "ana@indra.es", crearEmpresa(1L, "Indra"));

        assertThrows(RuntimeException.class, () -> servicio.guardarContacto(contacto));
        verify(contactoDAO, never()).save(any());
    }

    @Test
    void guardarConCorreoNoValidoLanzaExcepcion() {
        Contacto contacto = crearContacto(null, "Ana López", "ana.indra.es", crearEmpresa(1L, "Indra"));

        assertThrows(RuntimeException.class, () -> servicio.guardarContacto(contacto));
        verify(contactoDAO, never()).save(any());
    }

    @Test
    void guardarContactoNuevoLlamaASaveYRegistraActividad() {
        simularTransaccion();
        Contacto contacto = crearContacto(null, "Ana López", "ana@indra.es", crearEmpresa(1L, "Indra"));

        servicio.guardarContacto(contacto);

        verify(contactoDAO).save(contacto);
        verify(servicioActividad).guardarActividad(TipoActividad.CONTACTO, null, "Nuevo contacto agregado en Indra: Ana López", null);
    }

    @Test
    void listarContactosPorEmpresaDevuelveSoloLosActivos() {
        simularTransaccion();
        Empresa empresa = crearEmpresa(1L, "Indra");
        Contacto borrado = crearContacto(2L, "Luis Pérez", "luis@indra.es", empresa);
        borrado.setActive(false);
        empresa.getContactos().add(crearContacto(1L, "Ana López", "ana@indra.es", empresa));
        empresa.getContactos().add(borrado);
        when(empresaDAO.findById(1L)).thenReturn(Optional.of(empresa));

        List<Contacto> resultado = servicio.listarContactosPorEmpresa(empresa);

        assertEquals(1, resultado.size());
        assertEquals("Ana López", resultado.get(0).getNombre());
    }
}
