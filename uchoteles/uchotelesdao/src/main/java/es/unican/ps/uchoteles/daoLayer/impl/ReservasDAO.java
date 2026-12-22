package es.unican.ps.uchoteles.daoLayer.impl;

import java.util.List;

import es.unican.ps.uchoteles.daoLayer.DataAccessException;
import es.unican.ps.uchoteles.daoLayer.IReservasDAOLocal;
import es.unican.ps.uchoteles.daoLayer.IReservasDAORemote;
import es.unican.ps.uchoteles.entities.Hotel;
import es.unican.ps.uchoteles.entities.Reserva;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;
import lombok.NoArgsConstructor;

@Stateless
@NoArgsConstructor 
public class ReservasDAO implements IReservasDAOLocal, IReservasDAORemote {

    @PersistenceContext(unitName = "ucHotelesPU")
    private EntityManager em;

    public ReservasDAO(EntityManager em) {
        this.em = em;
    }

    @Override
    public Reserva crearReserva(Reserva reserva) throws DataAccessException {
        try {
            if (reserva == null) {
                return null;
            }
            em.persist(reserva);
            em.flush();
            return reserva;
        } catch (PersistenceException e) {
            throw new DataAccessException("Error en el Acceso de Datos", e);
        }
    }

    @Override
    public Reserva reserva(int id) throws DataAccessException {
        try {
            return em.find(Reserva.class, id);
        } catch (PersistenceException e) {
            throw new DataAccessException("Error en el Acceso de Datos", e);
        }
    }

    @Override
    public List<Reserva> reservas() throws DataAccessException {
        try {
            return em.createQuery("SELECT r FROM Reserva r ORDER BY r.fechaEntrada", Reserva.class).getResultList();
        } catch (PersistenceException e) {
            throw new DataAccessException("Error en el Acceso de Datos", e);
        }
    }

    @Override
    public Boolean modificarReserva(Reserva reserva) throws DataAccessException {
        
        try {
            em.merge(reserva);
            return true;
        } catch (PersistenceException e) {
            throw new DataAccessException("Error en el Acceso de Datos", e);
        }
    }

    @Override
    public Reserva eliminarReserva(Reserva reserva) throws DataAccessException {
        try {
            Reserva eliminada = em.find(Reserva.class, reserva.getId());
            if (eliminada == null) {
                throw new DataAccessException("Error en el Acceso de Datos");
            }
            em.remove(eliminada);
            return eliminada;
        } catch (PersistenceException e) {
            throw new DataAccessException("Error en el Acceso de Datos", e);
        }
    }
        

    @Override
    public List<Reserva> reservasPorHotel(Hotel hotel) throws DataAccessException {
        try {
            return em.createQuery(
                "SELECT r FROM Reserva r WHERE r.hotel.id = :idHotel ORDER BY r.fechaEntrada",
                Reserva.class)
                .setParameter("idHotel", hotel.getId())
                .getResultList();
        } catch (PersistenceException e) {
            throw new DataAccessException("Error al consultar las reservas del hotel", e);
        }
    }

}
