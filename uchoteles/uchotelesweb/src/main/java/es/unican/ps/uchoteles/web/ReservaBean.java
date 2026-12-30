package es.unican.ps.uchoteles.web;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import es.unican.ps.uchoteles.businessLayer.IBusquedaHotelLocal;
import es.unican.ps.uchoteles.businessLayer.IGestionReservasCliente.FechasNoValidasException;
import es.unican.ps.uchoteles.businessLayer.IGestionReservasClienteLocal;
import es.unican.ps.uchoteles.daoLayer.DataAccessException;
import es.unican.ps.uchoteles.entities.Cliente;
import es.unican.ps.uchoteles.entities.DatosPago;
import es.unican.ps.uchoteles.entities.Habitacion;
import es.unican.ps.uchoteles.entities.Hotel;
import es.unican.ps.uchoteles.entities.Reserva;
import es.unican.ps.uchoteles.entities.ReservaTipoHabitacion;
import es.unican.ps.uchoteles.entities.TipoHabitacion;
import es.unican.ps.uchoteles.entities.TipoTarjeta;
import jakarta.ejb.EJB;
import jakarta.ejb.EJBException;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Named
@SessionScoped
@NoArgsConstructor @Getter @Setter
public class ReservaBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private IBusquedaHotelLocal busquedaHotel;

    @EJB
    private IGestionReservasClienteLocal gestionReservas;

    private String nombreHotel;
    private String localidad;
    private List<Hotel> hoteles = new ArrayList<>();
    private LocalDate fechaEntrada;
    private LocalDate fechaSalida;
    private Hotel hotelSeleccionado;

    private List<Habitacion> disponibles = new ArrayList<>();
    private Map<TipoHabitacion, Integer> cantidades = new HashMap<>();

    private Reserva reservaEnCurso;
    private double importeTotal;
    private Cliente cliente = new Cliente();
    private DatosPago datosPago = new DatosPago();

    private int idReserva;


    public String buscar() {
        try {
            hoteles = new ArrayList<>();
            if (nombreHotel != null && !nombreHotel.trim().isEmpty()) {
                Hotel h = busquedaHotel.buscarHotelNombre(nombreHotel.trim());
                if (h == null) {
                    error("formBusqueda:nombreHotel", "Hotel no encontrado");
                    return null;
                }
                hoteles.add(h);
            } else if (localidad != null && !localidad.trim().isEmpty()) {
                List<Hotel> encontrados = busquedaHotel.buscarHotelesLocalidad(localidad.trim());
                if (encontrados == null || encontrados.isEmpty()) {
                    error("formBusqueda:localidad", "No existen hoteles para esa localidad");
                    return null;
                }
                hoteles = encontrados;
            } else {
                error("formBusqueda:nombreHotel", "Introduzca el nombre del hotel o la localidad");
                return null;
            }
            return "listaHoteles.xhtml";
        } catch (DataAccessException e) {
            error("formBusqueda:botonBuscar", "Error en acceso a datos");
            return null;
        }
    }

    public String verDisponibilidad(Hotel hotel) {
        this.hotelSeleccionado = hotel;
        try {
            List<Habitacion> encontradas =
                    gestionReservas.consultarDisponibilidad(hotel, fechaEntrada, fechaSalida);
            if (encontradas == null || encontradas.isEmpty()) {
                error(null, "No hay disponibilidad, pruebe otras fechas");
                return null;
            }
            disponibles = encontradas;
            cantidades = new HashMap<>();
            for (Habitacion h : encontradas) {
                cantidades.put(h.getTipo(), 0);
            }
            return "disponibilidad.xhtml";
        } catch (FechasNoValidasException e) {
            error(null, "La fecha de salida debe ser posterior a la de entrada");
            return null;
        } catch (DataAccessException e) {
            error(null, "Error en acceso a datos");
            return null;
        }
    }

    public String reservar() {
        Reserva reserva = new Reserva();
        reserva.setHotel(hotelSeleccionado);
        reserva.setFechaEntrada(fechaEntrada);
        reserva.setFechaSalida(fechaSalida);

        List<ReservaTipoHabitacion> pedidas = new ArrayList<>();
        for (Habitacion disp : disponibles) {
            Integer cantidad = cantidades.get(disp.getTipo());
            if (cantidad != null && cantidad < 0) {
                error(null, "El número de habitaciones no puede ser negativo");
                return null;
            }
            if (cantidad != null && cantidad > 0) {
                for (Habitacion real : hotelSeleccionado.getHabitaciones()) {
                    if (real.equals(disp)) {
                        pedidas.add(new ReservaTipoHabitacion(cantidad, real));
                    }
                }
            }
        }
        if (pedidas.isEmpty()) {
            error(null, "Seleccione al menos una habitación");
            return null;
        }
        reserva.setHabitacionesReservadas(pedidas);

        try {
            importeTotal = gestionReservas.bloquearHabitaciones(reserva);
            reservaEnCurso = reserva;
            cliente = new Cliente();
            datosPago = new DatosPago();
            return "datosReserva.xhtml";
        } catch (IllegalArgumentException | EJBException e) {
            error(null, mensajeNegocio(e));
            return null;
        } catch (DataAccessException e) {
            error(null, "Error en acceso a datos");
            return null;
        }
    }

    public String confirmar() {
        reservaEnCurso.setCliente(cliente);
        reservaEnCurso.setDatosPago(datosPago);
        try {
            idReserva = gestionReservas.reservar(reservaEnCurso);
            return "confirmacion.xhtml";
        } catch (IllegalStateException | EJBException e) {
            error(null, mensajeNegocio(e));
            return null;
        } catch (DataAccessException e) {
            error(null, "Error en acceso a datos");
            return null;
        }
    }

    public String cerrar() {
        nombreHotel = null;
        localidad = null;
        hoteles = new ArrayList<>();
        fechaEntrada = null;
        fechaSalida = null;
        hotelSeleccionado = null;
        disponibles = new ArrayList<>();
        cantidades = new HashMap<>();
        reservaEnCurso = null;
        importeTotal = 0;
        cliente = new Cliente();
        datosPago = new DatosPago();
        return "index.xhtml";
    }

    public TipoTarjeta[] getTiposTarjeta() {
        return TipoTarjeta.values();
    }

    /**
     * Determina el mensaje del error.
     */
    private String mensajeNegocio(Exception e) {
    Throwable causa = e;
    if (e instanceof EJBException && e.getCause() != null) {
        causa = e.getCause();
    }        
    if ((causa instanceof IllegalArgumentException || causa instanceof IllegalStateException)
                && causa.getMessage() != null) {
            return causa.getMessage();
        }
        return "Error en acceso a datos";
    }

    /**
     * Muestra mensaje por pantalla.
     */
    private void error(String clientId, String mensaje) {
        FacesContext ctx = FacesContext.getCurrentInstance();
        ctx.addMessage(clientId,
                new FacesMessage(FacesMessage.SEVERITY_WARN, "Error", mensaje));
    }
}