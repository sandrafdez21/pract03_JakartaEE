package es.unican.ps.uchoteles.businessLayer;

import java.time.LocalDate;
import java.util.List;

import es.unican.ps.uchoteles.daoLayer.DataAccessException;
import es.unican.ps.uchoteles.entities.Habitacion;
import es.unican.ps.uchoteles.entities.Hotel;
import es.unican.ps.uchoteles.entities.Reserva;

public interface IGestionReservasCliente {

    /**
     * FechasNoValidasException Excepcion que indica que las fechas 
     * introducidas no son validas.
     */
    @SuppressWarnings("serial")
	public static class FechasNoValidasException extends Exception {
	}

    /**
     * Funcion que obtiene la disponibilidad de un hotel en concreto.
     * @param hotel Hotel que se quiere conocer su disponibilidad.
     * @param fechaEntrada Fecha en la que se desea comenzar a hospedarse.
     * @param fechaSalida Fecha en la que se desea abandonar el hotel.
     * @return Devuelve una lista con los tipos de habitaciones disponibles,
     * el precio por noche y el numero de habitaciones disponibles de cada una.
     * La lista estara vacia si no hay disponibilidad.
     * @throws DataAccessException en el caso de que no se pueda acceder a 
     *         la unidad de persistencia.
     * @throws FechasNoValidasException en el caso de que las fechas introducidas
     *         no sean validas.
     */
    public List<Habitacion> consultarDisponibilidad(Hotel hotel, LocalDate fechaEntrada, 
        LocalDate fechaSalida) throws DataAccessException, FechasNoValidasException;

    /**
     * Funcion que permite obtener una reserva concreta a partir de su id
     * y verificando el dni introducido.
     * @param id Id de la reserva deseada.
     * @param dni DNI de la persona asociada a dicha reserva.
     * @return Todos los datos de la reserva encontrada. Lanzara excepcion
     * si no se encuentra la reserva o si el dni no coincida.
     * @throws DataAccessException en el caso de que no se pueda acceder a 
     *         la unidad de persistencia.
     */
    public Reserva consultarReserva(int id, String dni) throws DataAccessException;

    /**
     * Funcion que permite cancelar una reserva concreta a partir de su id
     * y verificando el dni introducido.
     * @param id Id de la reserva a eliminar.
     * @param dni DNI de la persona asociada a dicha reserva.
     * @return Los datos de la reserva eliminada. Lanzara excepcion
     * si no se encuentra la reserva o si el dni no coincida, tambien en el caso
     * de que se haya excedido el limite en que se permite cancelar las reservas. 
     * @throws DataAccessException en el caso de que no se pueda acceder a 
     *         la unidad de persistencia.
     */
    public Reserva cancelarReserva(int id, String dni) throws DataAccessException;

    /**
     * Funcion que permite efectuar una reserva.
     * @param reserva La reserva provisional que se pretende hacer.
     * @return Devuelve el identificador de la reserva efectuada. En caso de
     * que el tiempo de bloque haya excedido los 10 min, lanzara una excepcion.
     * @throws DataAccessException en el caso de que no se pueda acceder a 
     *         la unidad de persistencia.
     */
    public int reservar(Reserva reserva) throws DataAccessException;

    /**
     * Funcion que bloquea unas habitaciones deseadas durante
     * 10 min con la finalidad de permitir la reserva de las mismas. 
     * Tambien se verifica que esas habitaciones sigan disponibles y se
     * calcula el importe total de la reserva.
     * @param reserva Reserva que contiene las habitaciones a bloquear.
     * @return El importe total de la reserva. En caso de que ya hayan sido
     * reservadas alguna de las habitaciones deseadas se lanzara una 
     * excepcion.
     * @throws DataAccessException en el caso de que no se pueda acceder a 
     *         la unidad de persistencia.
     */
    public double bloquearHabitaciones(Reserva reserva) throws DataAccessException;
}