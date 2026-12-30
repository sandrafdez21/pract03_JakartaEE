package es.unican.ps.uchoteles.businessLayer;

import java.util.List;

import es.unican.ps.uchoteles.daoLayer.DataAccessException;
import es.unican.ps.uchoteles.entities.Hotel;

public interface IBusquedaHotel {

    /**
     * Funcion que permite realizar una busqueda de un hotel a partir
     * de su nombre completo.
     * @param nombreHotel Nombre del hotel deseado.
     * @return El hotel deseado, en caso de no encontrarlo, devuelve null.
     *         Si no se introduce un nombre, se devuelve una excepcion.
     * @throws DataAccessException en el caso de que no se pueda acceder a 
     *         la unidad de persistencia.
     */
    public Hotel buscarHotelNombre(String nombreHotel) throws DataAccessException;

    /**
     * Funcion que permite realizar una busqueda de hoteles a partir
     * de su localidad.
     * @param localidad Nombre de la localidad deseada
     * @return Una lista con los hoteles cuya localidad es coincidente con
     *         la deseada. En caso se que no exista ningún hotel con dicha
     *         característica, la lista estara vacia.
     *         Si no se introduce un nombre, se devuelve una excepcion.
     * @throws DataAccessException en el caso de que no se pueda acceder a 
     *         la unidad de persistencia.
     */
    public List<Hotel> buscarHotelesLocalidad(String localidad) throws DataAccessException;
}
