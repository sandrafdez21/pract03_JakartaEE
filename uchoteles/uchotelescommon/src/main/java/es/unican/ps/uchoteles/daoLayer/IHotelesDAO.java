package es.unican.ps.uchoteles.daoLayer;

import java.util.List;

import es.unican.ps.uchoteles.entities.Hotel;

public interface IHotelesDAO {
    public Hotel creaHotel(Hotel hotel) throws DataAccessException;
    public Hotel hotel(String nombre) throws DataAccessException;
    public List<Hotel> hotelesPorLocalidad(String Localidad) throws DataAccessException;
    public List<Hotel> hoteles() throws DataAccessException;
    public Boolean modificarHotel(Hotel hotel) throws DataAccessException;
    public Hotel eliminarHotel(Hotel hotel) throws DataAccessException;
}
