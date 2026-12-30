package es.unican.ps.uchoteles.daoLayer.impl;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import es.unican.ps.uchoteles.daoLayer.DataAccessException;
import es.unican.ps.uchoteles.entities.Categoria;
import es.unican.ps.uchoteles.entities.Cliente;
import es.unican.ps.uchoteles.entities.DatosPago;
import es.unican.ps.uchoteles.entities.Habitacion;
import es.unican.ps.uchoteles.entities.Hotel;
import es.unican.ps.uchoteles.entities.Reserva;
import es.unican.ps.uchoteles.entities.ReservaTipoHabitacion;
import es.unican.ps.uchoteles.entities.TipoHabitacion;
import es.unican.ps.uchoteles.entities.TipoTarjeta;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;

public class ReservasDAOTest {

    @Mock
    private EntityManager em;

    private ReservasDAO sut;
    private Hotel hotel;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        sut = new ReservasDAO(em);
        hotel = new Hotel("hotel1", "dir", "Santander", Categoria._4_STARS);
    }

    private Reserva crearReservaCompleta() {
        Cliente cliente = new Cliente();
        cliente.setDni("11111111D");
        cliente.setNombre("Sandra");
        cliente.setPrimerApellido("Fernández");
        cliente.setSegundoApellido("Pellón");
        cliente.setEmail("sandra@ejemplo.es");

        DatosPago pago = new DatosPago();
        pago.setTipo(TipoTarjeta.VISA);
        pago.setNumTarjeta("1234567891234567");
        pago.setCvc(123);
        pago.setMesCaducidad(12);
        pago.setAnhoCaducidad(2028);

        List<ReservaTipoHabitacion> tipos = new ArrayList<>();
        tipos.add(new ReservaTipoHabitacion(1, new Habitacion(100, 5, TipoHabitacion.DOBLE)));
        tipos.add(new ReservaTipoHabitacion(1, new Habitacion(50, 2, TipoHabitacion.INDIVIDUAL)));

        Reserva reserva = new Reserva();
        reserva.setFechaEntrada(LocalDate.of(2026, 11, 22));
        reserva.setFechaSalida(LocalDate.of(2026, 11, 25));
        reserva.setHotel(hotel);
        reserva.setCliente(cliente);
        reserva.setDatosPago(pago);
        reserva.setHabitacionesReservadas(tipos);
        return reserva;
    }

    /**
     * UCD.1a: Se añade una reserva no existente
     */
    @Test
    public void testCrearReservaNoExistente() throws DataAccessException {
        Reserva reserva1 = crearReservaCompleta();

        Reserva resultado = sut.crearReserva(reserva1);

        assertSame(reserva1, resultado);
        verify(em, times(1)).persist(reserva1);
    }

    /**
     * UCD.1b: Se trata de añadir una reserva nula
     */
    @Test
    public void testCrearReservaNula() throws DataAccessException {
        Reserva reserva2 = null;

        Reserva resultado = sut.crearReserva(reserva2);

        assertNull(resultado);
        verify(em, never()).persist(any());
    }

    /**
     * UCD.1c: Excepción durante la persistencia de la reserva
     */
    @Test
    public void testCrearReservaErrorPersistencia() {
        Reserva reserva3 = crearReservaCompleta();
        doThrow(new PersistenceException()).when(em).persist(reserva3);

        assertThrows(DataAccessException.class, () -> sut.crearReserva(reserva3));
    }
}