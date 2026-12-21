package es.unican.ps.uchoteles.daoLayer;

import java.util.List;

import es.unican.ps.uchoteles.entities.Cliente;

public interface IClientesDAO {
    public Cliente crearCliente(Cliente cliente) throws DataAccessException;
    public Cliente cliente(String dni) throws DataAccessException;
    public List<Cliente> clientes() throws DataAccessException;
    public Boolean modificarCliente(Cliente cliente) throws DataAccessException;
    public Cliente eliminarCliente(Cliente cliente) throws DataAccessException;
}
