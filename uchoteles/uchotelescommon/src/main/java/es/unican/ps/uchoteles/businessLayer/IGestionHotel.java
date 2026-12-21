package es.unican.ps.uchoteles.businessLayer;

import java.util.List;

import es.unican.ps.uchoteles.daoLayer.DataAccessException;
import es.unican.ps.uchoteles.entities.Habitacion;
import es.unican.ps.uchoteles.entities.Hotel;
import es.unican.ps.uchoteles.entities.TipoHabitacion;

public interface IGestionHotel {
    public Boolean anhadirTipoHabitacion(String nombreHotel, Habitacion habitacion) throws DataAccessException;
    public Hotel modificarHabitaciones(String nombreHotel, List<Habitacion> habitaciones) throws DataAccessException;
    public Boolean eliminarTipoHabitacion(String nombreHotel, TipoHabitacion tipoHabitacion) throws DataAccessException;
}
