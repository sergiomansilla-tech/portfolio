package portfolio.util;

/**
 * Error controlado del flujo conversacional. El mensaje es apto para mostrarse
 * al visitante: nunca debe contener credenciales, rutas ni detalles internos.
 */
public class ChatException extends Exception {

    private final int status;

    public ChatException(int status, String publicMessage) {
        super(publicMessage);
        this.status = status;
    }

    public ChatException(int status, String publicMessage, Throwable cause) {
        super(publicMessage, cause);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }
}
