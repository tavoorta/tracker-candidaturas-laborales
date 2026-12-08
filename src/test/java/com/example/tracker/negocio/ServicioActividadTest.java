package com.example.tracker.negocio;

import com.example.tracker.datos.DAO.DAO;
import com.example.tracker.datos.enums.Estado;
import com.example.tracker.datos.enums.TipoActividad;
import com.example.tracker.datos.modelo.Actividad;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServicioActividadTest {

    @Mock
    private DAO<Actividad> actividadDAO;
    @Mock
    private SessionFactory sessionFactory;
    @Mock
    private Session session;
    @Mock
    private Transaction transaccion;

    private ServicioActividad servicio;

    @BeforeEach
    void setUp() {
        servicio = new ServicioActividad(actividadDAO, sessionFactory);
    }

    /** Simula la sesión y la transacción de Hibernate. */
    private void simularTransaccion() {
        when(sessionFactory.getCurrentSession()).thenReturn(session);
        when(session.getTransaction()).thenReturn(transaccion);
    }

    private Actividad crearActividad(Long id, LocalDateTime fecha) {
        return new Actividad(id, null, TipoActividad.CAMBIO_ESTADO, Estado.PENDIENTE, "actividad " + id, fecha, true);
    }

    @Test
    void listarRecientesDevuelveLaMasRecientePrimero() {
        simularTransaccion();
        LocalDateTime ahora = LocalDateTime.now();
        when(actividadDAO.findAll()).thenReturn(List.of(
                crearActividad(1L, ahora.minusDays(2)),
                crearActividad(2L, ahora)));

        List<Actividad> resultado = servicio.listarActividadesRecientes(5);

        assertEquals(2L, resultado.get(0).getActividadId());
    }
}
