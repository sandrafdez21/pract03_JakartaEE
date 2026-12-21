package es.unican.ps.uchoteles.daoLayer;

public class DataAccessException extends Exception {

    public DataAccessException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    public DataAccessException(String mensaje) {
        super(mensaje);
    }

}
