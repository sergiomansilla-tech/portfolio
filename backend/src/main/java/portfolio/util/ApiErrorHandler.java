package portfolio.util;

import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.logging.Logger;

public final class ApiErrorHandler {

    private static final Logger LOG = Logger.getLogger(ApiErrorHandler.class.getName());

    private ApiErrorHandler() {
    }

    public static void handle(HttpServletResponse response, Exception exception) throws IOException {
        int status;
        String message;

        if (exception instanceof ResourceNotFoundException) {
            status = HttpServletResponse.SC_NOT_FOUND;
            message = "No se pudo obtener la información";
            LOG.warning("Recurso no encontrado: " + exception.getMessage());
        } else if (exception instanceof FirestoreConnectionException
                || exception instanceof RepositoryException) {
            status = HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
            message = "No se pudo conectar con la fuente de datos";
            LOG.severe("Error de Firestore: " + exception.getClass().getSimpleName());
        } else {
            status = HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
            message = "No se pudo obtener la información";
            LOG.severe("Error inesperado: " + exception.getClass().getSimpleName());
        }

        JsonWriter.write(response, status, ApiResponse.error(message));
    }
}
