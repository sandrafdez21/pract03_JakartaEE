package es.unican.ps.uchoteles.daoLayer;

import java.util.List;

import es.unican.ps.uchoteles.entities.Cliente;

public interface IClientesDAO {

    /**
     * Almacena un nuevo cliente en la base de datos.
     * @param cliente cliente a crear.
     * @return el cliente almacenado, o null si el cliente recibido es null.
     * @throws DataAccessException si se produce un error de persistencia.
     */
    public Cliente crearCliente(Cliente cliente) throws DataAccessException;

    /**
     * Busca un cliente por su DNI.
     * @param dni DNI del cliente.
     * @return el cliente encontrado, o null si no existe ninguno con ese DNI.
     * @throws DataAccessException si se produce un error de acceso a datos.
     */
    public Cliente cliente(String dni) throws DataAccessException;

    /**
     * Obtiene todos los clientes almacenados.
     * @return lista de clientes (vacía si no hay ninguno).
     * @throws DataAccessException si se produce un error de acceso a datos.
     */
    public List<Cliente> clientes() throws DataAccessException;

    /**
     * Actualiza en la base de datos los datos de un cliente existente.
     * @param cliente cliente con los datos modificados.
     * @return true si la modificación se ha realizado, false en caso contrario.
     * @throws DataAccessException si se produce un error de acceso a datos.
     */
    public Boolean modificarCliente(Cliente cliente) throws DataAccessException;

    /**
     * Elimina un cliente de la base de datos.
     *
     * @param cliente cliente a eliminar.
     * @return el cliente eliminado.
     * @throws DataAccessException si el cliente no existe o se produce un error
     *                             de acceso a datos.
     */
    public Cliente eliminarCliente(Cliente cliente) throws DataAccessException;
}
