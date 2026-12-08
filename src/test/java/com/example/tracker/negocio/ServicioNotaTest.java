package com.example.tracker.negocio;

import com.example.tracker.datos.DAO.DAO;
import com.example.tracker.datos.modelo.Nota;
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
class ServicioNotaTest {

    @Mock
    private DAO<Nota> notaDAO;
    @Mock
    private DAO<Oferta> ofertaDAO;
    @Mock
    private SessionFactory sessionFactory;
    @Mock
    private Session session;
    @Mock
    private Transaction transaccion;

    private ServicioNota servicio;

    @BeforeEach
    void setUp() {
        servicio = new ServicioNota(notaDAO, ofertaDAO, sessionFactory);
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

    @Test
    void agregarNotaVaciaLanzaExcepcion() {
        assertThrows(RuntimeException.class, () -> servicio.guardarNota(crearOferta(1L), " "));
        verify(notaDAO, never()).save(any());
    }

    @Test
    void listarPorOfertaDevuelveSoloLasActivas() {
        simularTransaccion();
        Oferta oferta = crearOferta(1L);
        oferta.getNotas().add(new Nota(1L, oferta, LocalDate.now(), "Enviado el CV", true));
        oferta.getNotas().add(new Nota(2L, oferta, LocalDate.now(), "Me llamaron", false));
        when(ofertaDAO.findById(1L)).thenReturn(Optional.of(oferta));

        List<Nota> resultado = servicio.listarNotasPorOferta(oferta);

        assertEquals(1, resultado.size());
        assertEquals("Enviado el CV", resultado.get(0).getContenido());
    }
}
