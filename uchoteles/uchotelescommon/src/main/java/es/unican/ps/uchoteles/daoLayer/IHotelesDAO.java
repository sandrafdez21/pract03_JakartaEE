package es.unican.ps.uchoteles.daoLayer;

import java.util.List;

import es.unican.ps.uchoteles.entities.Hotel;

public interface IHotelesDAO {
    /**
     * Almacena un nuevo hotel en la base de datos, junto con sus habitaciones.
     * @param hotel hotel a crear.
     * @return el hotel almacenado, o null si el hotel recibido es null.
     * @throws DataAccessException si se produce un error de persistencia.
     */
    public Hotel creaHotel(Hotel hotel) throws DataAccessException;
    
    /**
     * Busca un hotel por su nombre.
     *
     * @param nombre nombre del hotel.
     * @return el hotel encontrado, o null si no existe ninguno con ese nombre.
     * @throws DataAccessException si se produce un error de acceso a datos.
     */
    public Hotel hotel(String nombre) throws DataAccessException;

    /**
     * Obtiene los hoteles de una localidad.
     * @param Localidad nombre de la localidad.
     * @return lista de hoteles de esa localidad (vacía si no hay ninguno).
     * @throws DataAccessException si se produce un error de acceso a datos.
     */
    public List<Hotel> hotelesPorLocalidad(String Localidad) throws DataAccessException;

    /**
     * Obtiene todos los hoteles almacenados.
     * @return lista de hoteles (vacía si no hay ninguno).
     * @throws DataAccessException si se produce un error de acceso a datos.
     */
    public List<Hotel> hoteles() throws DataAccessException;

    /**
     * Actualiza en la base de datos los datos de un hotel existente.
     * @param hotel hotel con los datos modificados.
     * @return true si la modificación se ha realizado.
     * @throws DataAccessException si se produce un error de acceso a datos.
     */
    public Boolean modificarHotel(Hotel hotel) throws DataAccessException;

    /**
     * Elimina un hotel de la base de datos.
     * @param hotel hotel a eliminar.
     * @return el hotel eliminado.
     * @throws DataAccessException si el hotel no existe o se produce un error
     *                             de acceso a datos.
     */
    public Hotel eliminarHotel(Hotel hotel) throws DataAccessException;
}
