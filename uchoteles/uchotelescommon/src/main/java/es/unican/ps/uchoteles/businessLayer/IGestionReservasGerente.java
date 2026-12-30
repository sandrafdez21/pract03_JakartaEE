package es.unican.ps.uchoteles.businessLayer;

import java.util.List;

import es.unican.ps.uchoteles.daoLayer.DataAccessException;
import es.unican.ps.uchoteles.entities.Reserva;

public interface IGestionReservasGerente {
    
    /**
     * Funcion que devuelve un listado completo con todas las reservas que
     * existen en un determinado hotel.
     * @param nombreHotel Nombre del hotel deseado.
     * @return Devuelve todas las reservas existentes en un hotel.
     * La lista estara vacia en caso de no existir reservas.
     * @throws DataAccessException en el caso de que no se pueda acceder a 
     *         la unidad de persistencia.
     */
    public List<Reserva> consultarReservasHotel(String nombreHotel) throws DataAccessException;

}
