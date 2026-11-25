package es.unican.ps.uchoteles.businessLayer.impl;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import es.unican.ps.uchoteles.businessLayer.IGestionReservasClienteLocal;
import es.unican.ps.uchoteles.businessLayer.IGestionReservasClienteRemote;
import es.unican.ps.uchoteles.businessLayer.IGestionReservasGerenteLocal;
import es.unican.ps.uchoteles.businessLayer.IGestionReservasGerenteRemote;
import es.unican.ps.uchoteles.daoLayer.DataAccessException;
import es.unican.ps.uchoteles.daoLayer.IClientesDAO;
import es.unican.ps.uchoteles.daoLayer.IHotelesDAO;
import es.unican.ps.uchoteles.daoLayer.IReservasDAO;
import es.unican.ps.uchoteles.entities.Cliente;
import es.unican.ps.uchoteles.entities.Habitacion;
import es.unican.ps.uchoteles.entities.Hotel;
import es.unican.ps.uchoteles.entities.Reserva;
import es.unican.ps.uchoteles.entities.ReservaTipoHabitacion;
import jakarta.annotation.Resource;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.ejb.Timeout;
import jakarta.ejb.Timer;
import jakarta.ejb.TimerConfig;
import jakarta.ejb.TimerService;

@Stateless
public class GestionReservas implements IGestionReservasClienteLocal, IGestionReservasClienteRemote,
        IGestionReservasGerenteLocal, IGestionReservasGerenteRemote {

    @EJB
    private IReservasDAO reservasDAO;

    @EJB
    private IClientesDAO clientesDAO;

    @EJB
    private IHotelesDAO hotelesDAO;

    @Resource
    private TimerService timerService;

    // Cola thread-safe compartida entre las instancias del pool @Stateless con los bloqueos activos
    private static final Queue<Reserva> reservasBloqueadas = new ConcurrentLinkedQueue<>();

    // 10 minutos en milisegundos (10 * 60 * 1000)
    private static final long TIEMPO_BLOQUEO_MS = 10 * 60 * 1000L;

    // Constructor sin parámetros obligatorio para que el contenedor EJB gestione el bean
    public GestionReservas() {
    }

    // Constructor de utilidad para inyección en pruebas unitarias
    public GestionReservas(IReservasDAO reservasDAO) {
        this.reservasDAO = reservasDAO;
    }

    /**
     * Combina las reservas ya almacenadas en BD con las reservas bloqueadas temporalmente de un hotel.
     */
    private List<Reserva> obtenerReservasYBloqueos(Hotel hotel) throws DataAccessException {
        List<Reserva> todas = new ArrayList<>(reservasDAO.reservasPorHotel(hotel));
        for (Reserva bloqueada : reservasBloqueadas) {
            if (bloqueada.getHotel() != null && bloqueada.getHotel().equals(hotel)) {
                todas.add(bloqueada);
            }
        }
        return todas;
    }

    @Override
    public List<Habitacion> consultarDisponibilidad(Hotel hotel, LocalDate fechaEntrada, LocalDate fechaSalida)
            throws DataAccessException, FechasNoValidasException {

        if (!fechaSalida.isAfter(fechaEntrada)) {
            throw new FechasNoValidasException();
        }

        List<Habitacion> habitacionesDisponibles = new ArrayList<>();
        List<Reserva> reservas = obtenerReservasYBloqueos(hotel);

        for (Habitacion h : hotel.getHabitaciones()) {

            int disponibles = h.getDisponibles();

            for (Reserva r : reservas) {

                if (r.getFechaEntrada().isBefore(fechaSalida) && r.getFechaSalida().isAfter(fechaEntrada)) {

                    for (ReservaTipoHabitacion rth : r.getHabitacionesReservadas()) {
                        if (rth.getHabitacion().equals(h)) {
                            disponibles = disponibles - rth.getNumHabitaciones();
                        }
                    }
                }
            }

            if (disponibles > 0) {
                Habitacion h2 = new Habitacion(h.getPrecioPorNoche(), disponibles, h.getTipo());
                habitacionesDisponibles.add(h2);
            }
        }

        return habitacionesDisponibles;
    }

    @Override
    public Reserva consultarReserva(int id, String dni) {
        Reserva reserva = reservasDAO.reserva(id);

        if (reserva == null) {
            throw new IllegalArgumentException("No existe reserva");
        }

        if (!reserva.getCliente().getDni().equals(dni)) {
            throw new IllegalArgumentException("Reserva no accesible");
        }

        return reserva;
    }

    @Override
    public Reserva cancelarReserva(int id, String dni) {

        Reserva reserva = consultarReserva(id, dni);

        if (ChronoUnit.DAYS.between(LocalDate.now(), reserva.getFechaEntrada()) < 2) {
            throw new IllegalArgumentException("Límite de cancelación de reserva sobrepasado");
        }

        return reservasDAO.eliminarReserva(reserva);
    }

    @Override
    public double bloquearHabitaciones(Reserva reserva) throws DataAccessException {
        long nochesTotales = ChronoUnit.DAYS.between(reserva.getFechaEntrada(), reserva.getFechaSalida());
        double importeTotal = 0.0;

        List<Reserva> reservasHotel = obtenerReservasYBloqueos(reserva.getHotel());

        for (ReservaTipoHabitacion rth : reserva.getHabitacionesReservadas()) {

            Habitacion hab = rth.getHabitacion();
            int cantidadSolicitada = rth.getNumHabitaciones();

            int disponiblesReales = hab.getDisponibles();

            for (Reserva r : reservasHotel) {
                if (r.getFechaEntrada().isBefore(reserva.getFechaSalida()) &&
                        r.getFechaSalida().isAfter(reserva.getFechaEntrada())) {

                    for (ReservaTipoHabitacion rthExistente : r.getHabitacionesReservadas()) {
                        if (rthExistente.getHabitacion().equals(hab)) {
                            disponiblesReales = disponiblesReales - rthExistente.getNumHabitaciones();
                        }
                    }
                }
            }

            if (disponiblesReales < cantidadSolicitada) {
                throw new IllegalArgumentException("Habitación de tipo " + hab.getTipo() + " no disponible");
            }

            importeTotal = importeTotal + (hab.getPrecioPorNoche() * cantidadSolicitada * nochesTotales);
        }

        reserva.setImporte(importeTotal);

        // Añadir la reserva a la cola de bloqueos y programar un timer de un solo disparo no persistente
        reservasBloqueadas.add(reserva);
        TimerConfig config = new TimerConfig(reserva, false);
        timerService.createSingleActionTimer(TIEMPO_BLOQUEO_MS, config);

        return importeTotal;
    }

    /**
     * Método callback invocado por el contenedor EJB al expirar los 10 minutos.
     */
    @Timeout
    public void liberarHabitaciones(Timer timer) {
        Serializable info = timer.getInfo();
        if (info instanceof Reserva) {
            reservasBloqueadas.remove((Reserva) info);
        }
    }

    @Override
    public int reservar(Reserva reserva) {
        // 1. Comprobar que el bloqueo temporal sigue activo y retirarlo de la cola
        if (!reservasBloqueadas.remove(reserva)) {
            throw new IllegalStateException("El tiempo de bloqueo de las habitaciones ha expirado");
        }

        // 2. Cancelar el temporizador pendiente asociado a esta reserva si sigue activo
        if (timerService != null) {
            for (Timer t : timerService.getTimers()) {
                if (reserva.equals(t.getInfo())) {
                    t.cancel();
                    break;
                }
            }
        }

        // 3. Persistir cliente (si no existe) y guardar la reserva definitiva
        Cliente cliente = reserva.getCliente();

        Cliente clienteExistente = clientesDAO.cliente(cliente.getDni());

        if (clienteExistente == null) {
            clientesDAO.crearCliente(cliente);
        } else {
            reserva.setCliente(clienteExistente);
        }

        Reserva reservaCreada = reservasDAO.crearReserva(reserva);

        return reservaCreada.getId();
    }

    @Override
    public List<Reserva> consultarReservasHotel(String nombreHotel) throws DataAccessException {
        return reservasDAO.reservasPorHotel(hotelesDAO.hotel(nombreHotel));
    }
}