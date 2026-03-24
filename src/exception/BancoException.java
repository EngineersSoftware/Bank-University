package exception;

/**
 * Excepción personalizada para errores del dominio bancario.
 *
 * Buena práctica: crear excepciones específicas del negocio permite
 * manejar errores con más contexto y claridad que las excepciones genéricas.
 */
public class BancoException extends RuntimeException {

    private final String codigoError;

    public BancoException(String codigoError, String mensaje) {
        super(mensaje);
        this.codigoError = codigoError;
    }

    public BancoException(String codigoError, String mensaje, Throwable causa) {
        super(mensaje, causa);
        this.codigoError = codigoError;
    }

    public String getCodigoError() {
        return codigoError;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s", codigoError, getMessage());
    }

}