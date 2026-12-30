package es.unican.ps.uchoteles.daoLayer;

import java.util.List;

import es.unican.ps.uchoteles.entities.Hotel;
import es.unican.ps.uchoteles.entities.Reserva;

public interface IReservasDAO {

    /**
     * Almacena una nueva reserva en la base de datos.
     * @param reserva reserva a crear.
     * @return la reserva almacenada, con su identificador ya asignado,
     *         o null si la reserva recibida es null.
     * @throws DataAccessException si se produce un error de persistencia.
     */
    public Reserva crearReserva(Reserva reserva) throws DataAccessException;

    /**
     * Busca una reserva por su identificador.
     * @param id identificador de la reserva.
     * @return la reserva encontrada, o null si no existe ninguna con ese id.
     * @throws DataAccessException si se produce un error de acceso a datos.
     */
    public Reserva reserva(int id) throws DataAccessException;

    /**
     * Obtiene todas las reservas almacenadas.
     * @return lista de reservas (vacía si no hay ninguna).
     * @throws DataAccessException si se produce un error de acceso a datos.
     */
    public List<Reserva> reservas() throws DataAccessException;

    /**
     * Actualiza en la base de datos los datos de una reserva existente.
     * @param reserva reserva con los datos modificados.
     * @return true si la modificación se ha realizado, false en el caso contrario.
     * @throws DataAccessException si se produce un error de acceso a datos.
     */
    public Boolean modificarReserva(Reserva reserva) throws DataAccessException;

    /**
     * Elimina una reserva de la base de datos.
     *
     * @param reserva reserva a eliminar.
     * @return la reserva eliminada.
     * @throws DataAccessException si la reserva no existe o se produce un error
     *                             de acceso a datos.
     */
    public Reserva eliminarReserva(Reserva reserva) throws DataAccessException;

    /**
     * Obtiene las reservas de un hotel.
     * @param hotel hotel cuyas reservas se quieren consultar.
     * @return lista de reservas del hotel (vacía si no tiene ninguna).
     * @throws DataAccessException si se produce un error de acceso a datos.
     */
    public List<Reserva> reservasPorHotel(Hotel hotel) throws DataAccessException;
}
