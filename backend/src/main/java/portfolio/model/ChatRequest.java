package portfolio.model;

import java.util.List;

/** Solicitud del visitante al endpoint POST /api/agente/chat. */
public class ChatRequest {

    private String mensaje;
    private String sesionId;
    private List<Mensaje> historial;

    public String getMensaje() {
        return mensaje;
    }

    public String getSesionId() {
        return sesionId;
    }

    public List<Mensaje> getHistorial() {
        return historial;
    }

    /** Mensaje de la conversacion. Roles permitidos desde el cliente: user, assistant. */
    public static class Mensaje {

        private String rol;
        private String contenido;

        public Mensaje() {
        }

        public Mensaje(String rol, String contenido) {
            this.rol = rol;
            this.contenido = contenido;
        }

        public String getRol() {
            return rol;
        }

        public String getContenido() {
            return contenido;
        }
    }
}
