package es.unican.ps.uchoteles.daoLayer;

import java.util.List;

import es.unican.ps.uchoteles.entities.Hotel;
import es.unican.ps.uchoteles.entities.Reserva;

public interface IReservasDAO {
    public Reserva crearReserva(Reserva reserva) throws DataAccessException;
    public Reserva reserva(int id) throws DataAccessException;
    public List<Reserva> reservas() throws DataAccessException;
    public Boolean modificarReserva(Reserva reserva) throws DataAccessException;
    public Reserva eliminarReserva(Reserva reserva) throws DataAccessException;
    public List<Reserva> reservasPorHotel(Hotel hotel) throws DataAccessException;
}
