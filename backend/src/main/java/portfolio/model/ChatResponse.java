package portfolio.model;

import java.util.List;

/** Respuesta del agente. {@code fuentes} solo se informa si la configuracion lo permite. */
public class ChatResponse {

    private final String respuesta;
    private final String sesionId;
    private final List<String> fuentes;
    private final Boolean simulado;

    public ChatResponse(String respuesta, String sesionId, List<String> fuentes) {
        this(respuesta, sesionId, fuentes, false);
    }

    public ChatResponse(String respuesta, String sesionId, List<String> fuentes, boolean simulado) {
        this.respuesta = respuesta;
        this.sesionId = sesionId;
        this.fuentes = fuentes;
        this.simulado = simulado ? Boolean.TRUE : null;
    }

    public String getRespuesta() {
        return respuesta;
    }

    public String getSesionId() {
        return sesionId;
    }

    public List<String> getFuentes() {
        return fuentes;
    }

    public Boolean getSimulado() {
        return simulado;
    }
}
