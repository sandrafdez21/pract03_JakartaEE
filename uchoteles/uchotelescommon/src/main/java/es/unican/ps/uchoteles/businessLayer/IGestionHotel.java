package es.unican.ps.uchoteles.businessLayer;

import java.util.List;

import es.unican.ps.uchoteles.daoLayer.DataAccessException;
import es.unican.ps.uchoteles.entities.Habitacion;
import es.unican.ps.uchoteles.entities.Hotel;
import es.unican.ps.uchoteles.entities.TipoHabitacion;

public interface IGestionHotel {

    /**
     * Funcion que permite anhadir una habitacion a un hotel en
     * concreto.
     * @param nombreHotel Nombre del hotel a modificar.
     * @param habitacion Habitacion a anhadir.
     * @return true si la habitacion ha sido anhadida correctamente y 
     *         false si no se ha podido anhadir.
     * @throws DataAccessException en el caso de que no se pueda acceder a 
     *         la unidad de persistencia.
     */
    public Boolean anhadirTipoHabitacion(String nombreHotel, Habitacion habitacion) throws DataAccessException;

    /**
     * Funcion que permite moodificar el conjunto de habitaciones de un hotel 
     * en concreto
     * @param nombreHotel Nombre del hotel a modificar.
     * @param habitaciones Lista de todas las habitaciones a modificar
     *        en el hotel.
     * @return El hotel con las habitaciones modificadas.
     * @throws DataAccessException en el caso de que no se pueda acceder a 
     *         la unidad de persistencia.
     */
    public Hotel modificarHabitaciones(String nombreHotel, List<Habitacion> habitaciones) throws DataAccessException;

    /**
     * Funcion que permite eliminar una habitacion a un hotel en
     * concreto, buscando dicha habitacion en funcion de su tipo.
     * @param nombreHotel Nombre del hotel a modificar.
     * @param tipoHabitacion Tipo de habitacion que se quiere eliminar.
     * @return true en caso de que se haya eliminado, false en el caso contrario.
     * @throws DataAccessException en el caso de que no se pueda acceder a 
     *         la unidad de persistencia.
     */
    public Boolean eliminarTipoHabitacion(String nombreHotel, TipoHabitacion tipoHabitacion) throws DataAccessException;
}
