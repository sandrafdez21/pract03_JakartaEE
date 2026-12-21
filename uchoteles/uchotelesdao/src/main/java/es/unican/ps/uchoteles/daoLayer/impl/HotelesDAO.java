package es.unican.ps.uchoteles.daoLayer.impl;

import java.util.List;

import es.unican.ps.uchoteles.daoLayer.DataAccessException;
import es.unican.ps.uchoteles.daoLayer.IHotelesDAOLocal;
import es.unican.ps.uchoteles.daoLayer.IHotelesDAORemote;
import es.unican.ps.uchoteles.entities.Hotel;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;
import lombok.NoArgsConstructor;

@Stateless
@NoArgsConstructor
public class HotelesDAO implements IHotelesDAOLocal, IHotelesDAORemote {

    @PersistenceContext(unitName = "ucHotelesPU")
    private EntityManager em;

    @Override
    public Hotel creaHotel(Hotel hotel) throws DataAccessException {
        try {
            if (hotel == null) {
                return null;
            }
            em.persist(hotel);
            return hotel;
        } catch (PersistenceException e) {
            throw new DataAccessException("Error en el Acceso de Datos", e);
        }
    }

    @Override
    public Hotel hotel(String nombre) throws DataAccessException {
        try {
            List<Hotel> list = em.createQuery(
                "SELECT h FROM Hotel h WHERE h.nombre = :nombre",
                Hotel.class)
                .setParameter("nombre", nombre)
                .getResultList();
                if (list.isEmpty()) {
                    return null;
                }
                return list.getFirst();
        } catch (PersistenceException e) {
            throw new DataAccessException("Error en el Acceso de Datos", e);
        }
    }

    @Override
    public List<Hotel> hotelesPorLocalidad(String Localidad) throws DataAccessException {
        try {
            return em.createQuery(
                "SELECT h FROM Hotel h WHERE h.localidad = :localidad",
                Hotel.class)
                .setParameter("localidad", Localidad)
                .getResultList();
        } catch (PersistenceException e) {
            throw new DataAccessException("Error en el Acceso de Datos", e);
        }
    }

    @Override
    public List<Hotel> hoteles() throws DataAccessException {
        try {
            return em.createQuery("SELECT h FROM Hotel h", Hotel.class).getResultList();
        } catch (PersistenceException e) {
            throw new DataAccessException("Error en el Acceso de Datos", e);
        }
    }

    @Override
    public Boolean modificarHotel(Hotel hotel) throws DataAccessException {
        try {
            em.merge(hotel);
            return true;
        } catch (PersistenceException e) {
            throw new DataAccessException("Error en el Acceso de Datos", e);
        }
    }

    @Override
    public Hotel eliminarHotel(Hotel hotel) throws DataAccessException {
        try {
            Hotel eliminado = em.find(Hotel.class, hotel.getId());
            if (eliminado == null) {
                throw new DataAccessException("Error en el Acceso de Datos");
            }
            em.remove(eliminado);
            return eliminado;
        } catch (PersistenceException e) {
            throw new DataAccessException("Error en el Acceso de Datos", e);
        }
    }

}
