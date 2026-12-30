package es.unican.ps.uchoteles.daoLayer;

public class DataAccessException extends Exception {

    /**
     * Excepcion con mensaje y causa
     * @param mensaje
     * @param causa
     */
    public DataAccessException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    /**
     * Excepcion con mensaje
     * @param mensaje
     */
    public DataAccessException(String mensaje) {
        super(mensaje);
    }

}
