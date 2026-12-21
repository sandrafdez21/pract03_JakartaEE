package es.unican.ps.uchoteles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.naming.Context;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.unican.ps.uchoteles.businessLayer.IGestionReservasCliente.FechasNoValidasException;
import es.unican.ps.uchoteles.businessLayer.IGestionReservasClienteRemote;
import es.unican.ps.uchoteles.daoLayer.IClientesDAORemote;
import es.unican.ps.uchoteles.daoLayer.IHotelesDAORemote;
import es.unican.ps.uchoteles.daoLayer.IReservasDAORemote;
import es.unican.ps.uchoteles.entities.Categoria;
import es.unican.ps.uchoteles.entities.Cliente;
import es.unican.ps.uchoteles.entities.Habitacion;
import es.unican.ps.uchoteles.entities.Hotel;
import es.unican.ps.uchoteles.entities.Reserva;
import es.unican.ps.uchoteles.entities.ReservaTipoHabitacion;
import es.unican.ps.uchoteles.entities.TipoHabitacion;
import jakarta.ejb.embeddable.EJBContainer;

public class GestionHotelesIT {

    private static EJBContainer ec;
    private static IGestionReservasClienteRemote sut;
    private static IHotelesDAORemote hotelesDAO;
    private static IReservasDAORemote reservasDAO;
    private static IClientesDAORemote clientesDAO;

    private Hotel hotel;
    private Cliente cliente;
    private List<Reserva> reservasCreadas;

    @BeforeAll
    public static void initContainer() throws Exception {
        java.sql.DriverManager.getDrivers();
        Map<String, Object> properties = new HashMap<>();
        properties.put("org.glassfish.ejb.embedded.glassfish.installation.root",
                System.getenv("GLASSFISH_HOME"));
        ec = EJBContainer.createEJBContainer(properties);

        Context ctx = ec.getContext();
        sut = (IGestionReservasClienteRemote) ctx.lookup(
                "java:global/ejb-app/ucHotelesBusiness/GestionReservas!es.unican.ps.uchoteles.businessLayer.IGestionReservasClienteRemote");
        hotelesDAO = (IHotelesDAORemote) ctx.lookup(
                "java:global/ejb-app/ucHotelesDAO/HotelesDAO!es.unican.ps.uchoteles.daoLayer.IHotelesDAORemote");
        reservasDAO = (IReservasDAORemote) ctx.lookup(
                "java:global/ejb-app/ucHotelesDAO/ReservasDAO!es.unican.ps.uchoteles.daoLayer.IReservasDAORemote");
        clientesDAO = (IClientesDAORemote) ctx.lookup(
                "java:global/ejb-app/ucHotelesDAO/ClientesDAO!es.unican.ps.uchoteles.daoLayer.IClientesDAORemote");
    }

    @AfterAll
    public static void closeContainer() throws Exception {
        if (ec != null) {
            ec.close();
        }
    }

    @BeforeEach
    public void setUp() throws Exception {
        reservasCreadas = new ArrayList<>();

        Hotel h = new Hotel("hotelIT", "dir", "Santander", Categoria._4_STARS);
        h.getHabitaciones().add(new Habitacion(100, 5, TipoHabitacion.DOBLE));
        h.getHabitaciones().add(new Habitacion(50, 2, TipoHabitacion.INDIVIDUAL));
        hotel = hotelesDAO.creaHotel(h);
        assertNotNull(hotel);

        Cliente c = new Cliente();
        c.setDni("IT000001A");
        c.setNombre("Test");
        c.setPrimerApellido("Uno");
        c.setSegundoApellido("Dos");
        c.setEmail("test@ejemplo.es");
        cliente = clientesDAO.crearCliente(c);
    }

    @AfterEach
    public void tearDown() throws Exception {
        for (Reserva r : reservasCreadas) {
            reservasDAO.eliminarReserva(r);
        }
        hotelesDAO.eliminarHotel(hotel);
        clientesDAO.eliminarCliente(cliente);
    }

    private Habitacion habitacionDeTipo(TipoHabitacion tipo) {
        for (Habitacion h : hotel.getHabitaciones()) {
            if (h.getTipo() == tipo) {
                return h;
            }
        }
        return null;
    }

    private Habitacion buscar(List<Habitacion> lista, TipoHabitacion tipo) {
        for (Habitacion h : lista) {
            if (h.getTipo() == tipo) {
                return h;
            }
        }
        return null;
    }

    private void crearReservaEnBD(LocalDate entrada, LocalDate salida, int dobles, int individuales)
            throws Exception {
        Reserva r = new Reserva();
        r.setHotel(hotel);
        r.setCliente(cliente);
        r.setFechaEntrada(entrada);
        r.setFechaSalida(salida);

        List<ReservaTipoHabitacion> lista = new ArrayList<>();
        lista.add(new ReservaTipoHabitacion(dobles, habitacionDeTipo(TipoHabitacion.DOBLE)));
        lista.add(new ReservaTipoHabitacion(individuales, habitacionDeTipo(TipoHabitacion.INDIVIDUAL)));
        r.setHabitacionesReservadas(lista);

        reservasCreadas.add(reservasDAO.crearReserva(r));
    }

    /** UGS.1a: disponibilidad parcial */
    @Test
    public void testConsultarDisponibilidadParcial() throws Exception {
        crearReservaEnBD(LocalDate.of(2026, 11, 20), LocalDate.of(2026, 11, 24), 2, 2);

        List<Habitacion> res = sut.consultarDisponibilidad(hotel,
                LocalDate.of(2026, 11, 22), LocalDate.of(2026, 11, 25));

        assertEquals(1, res.size());
        assertEquals(TipoHabitacion.DOBLE, res.get(0).getTipo());
        assertEquals(3, res.get(0).getDisponibles());
    }

    /** UGS.1b: disponibilidad total (la reserva no solapa) */
    @Test
    public void testConsultarDisponibilidadTotal() throws Exception {
        crearReservaEnBD(LocalDate.of(2026, 11, 25), LocalDate.of(2026, 11, 28), 5, 2);

        List<Habitacion> res = sut.consultarDisponibilidad(hotel,
                LocalDate.of(2026, 11, 22), LocalDate.of(2026, 11, 25));

        assertEquals(2, res.size());
        assertEquals(5, buscar(res, TipoHabitacion.DOBLE).getDisponibles());
        assertEquals(2, buscar(res, TipoHabitacion.INDIVIDUAL).getDisponibles());
    }

    /** UGS.1c: sin disponibilidad */
    @Test
    public void testConsultarDisponibilidadSinDisponibilidad() throws Exception {
        crearReservaEnBD(LocalDate.of(2026, 11, 21), LocalDate.of(2026, 11, 26), 5, 2);

        List<Habitacion> res = sut.consultarDisponibilidad(hotel,
                LocalDate.of(2026, 11, 22), LocalDate.of(2026, 11, 25));

        assertEquals(0, res.size());
    }

    /** UGS.1d: fechas no válidas */
    @Test
    public void testConsultarDisponibilidadFechasInvalidas() {
        assertThrows(FechasNoValidasException.class, () -> sut.consultarDisponibilidad(hotel,
                LocalDate.of(2026, 11, 25), LocalDate.of(2026, 11, 22)));
    }
}