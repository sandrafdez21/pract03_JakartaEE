package es.unican.ps.uchoteles.daoLayer.impl;

import java.util.List;

import es.unican.ps.uchoteles.daoLayer.DataAccessException;
import es.unican.ps.uchoteles.daoLayer.IClientesDAOLocal;
import es.unican.ps.uchoteles.daoLayer.IClientesDAORemote;
import es.unican.ps.uchoteles.entities.Cliente;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;
import lombok.NoArgsConstructor;

@Stateless
@NoArgsConstructor
public class ClientesDAO implements IClientesDAOLocal, IClientesDAORemote {

    @PersistenceContext(unitName = "ucHotelesPU")
    private EntityManager em;

    @Override
    public Cliente crearCliente(Cliente cliente) throws DataAccessException {
        try {
            if (cliente == null) {
                return null;
            }
            em.persist(cliente);
            return cliente;
        } catch (PersistenceException e) {
            throw new DataAccessException("Error en el Acceso de Datos", e);
        }
    }

    @Override
    public Cliente cliente(String dni) throws DataAccessException {
        try {
            return em.find(Cliente.class, dni);
        } catch (PersistenceException e) {
            throw new DataAccessException("Error en el Acceso de Datos", e);
        }
    }

    @Override
    public List<Cliente> clientes() throws DataAccessException {
        try {
            return em.createQuery("SELECT c FROM Cliente c", Cliente.class).getResultList();
        } catch (PersistenceException e) {
            throw new DataAccessException("Error en el Acceso de Datos", e);
        }
    }

    @Override
    public Boolean modificarCliente(Cliente cliente) throws DataAccessException {
        try {
            em.merge(cliente);
            return true;
        } catch (PersistenceException e) {
            throw new DataAccessException("Error en el Acceso de Datos", e);
        }
    }

    @Override
    public Cliente eliminarCliente(Cliente cliente) throws DataAccessException {
        try {
            Cliente eliminado = em.find(Cliente.class, cliente.getDni());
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
