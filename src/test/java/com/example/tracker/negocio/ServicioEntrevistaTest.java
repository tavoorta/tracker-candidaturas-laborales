package com.example.tracker.negocio;

import com.example.tracker.datos.DAO.DAO;
import com.example.tracker.datos.enums.Estado;
import com.example.tracker.datos.enums.TipoEntrevista;
import com.example.tracker.datos.modelo.Entrevista;
import com.example.tracker.datos.modelo.Oferta;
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
class ServicioEntrevistaTest {

    @Mock
    private DAO<Entrevista> entrevistaDAO;
    @Mock
    private DAO<Oferta> ofertaDAO;
    @Mock
    private SessionFactory sessionFactory;
    @Mock
    private Session session;
    @Mock
    private Transaction transaccion;

    private ServicioEntrevista servicio;

    @BeforeEach
    void setUp() {
        servicio = new ServicioEntrevista(entrevistaDAO, ofertaDAO, sessionFactory);
    }

    /** Simula la sesión y la transacción de Hibernate. */
    private void simularTransaccion() {
        when(sessionFactory.getCurrentSession()).thenReturn(session);
        when(session.getTransaction()).thenReturn(transaccion);
    }

    private Oferta crearOferta(Long id) {
        Oferta oferta = new Oferta();
        oferta.setOfertaId(id);
        return oferta;
    }

    private Entrevista crearEntrevista(Long id, Oferta oferta, LocalDate fecha) {
        return new Entrevista(id, oferta, fecha, TipoEntrevista.RRHH, "", Estado.PENDIENTE, true);
    }

    @Test
    void guardarSinTipoLanzaExcepcion() {
        Entrevista entrevista = crearEntrevista(null, crearOferta(1L), LocalDate.now());
        entrevista.setTipo(null);

        assertThrows(RuntimeException.class, () -> servicio.guardarEntrevista(entrevista));
        verify(entrevistaDAO, never()).save(any());
    }

    @Test
    void listarPorOfertaDevuelveSoloLasActivas() {
        simularTransaccion();
        Oferta oferta = crearOferta(1L);
        Entrevista borrada = crearEntrevista(11L, oferta, LocalDate.now());
        borrada.setActive(false);
        oferta.getEntrevistas().add(crearEntrevista(10L, oferta, LocalDate.now()));
        oferta.getEntrevistas().add(borrada);
        when(ofertaDAO.findById(1L)).thenReturn(Optional.of(oferta));

        List<Entrevista> resultado = servicio.listarEntrevistasPorOferta(oferta);

        assertEquals(1, resultado.size());
        assertEquals(10L, resultado.get(0).getEntrevistaId());
    }

    @Test
    void listarProximasNoIncluyeLasPasadas() {
        simularTransaccion();
        Oferta oferta = crearOferta(1L);
        when(entrevistaDAO.findAll()).thenReturn(List.of(
                crearEntrevista(10L, oferta, LocalDate.now().minusDays(1)),
                crearEntrevista(11L, oferta, LocalDate.now().plusDays(3))));

        List<Entrevista> resultado = servicio.listarProximasEntrevistas(5);

        assertEquals(1, resultado.size());
        assertEquals(11L, resultado.get(0).getEntrevistaId());
    }
}
