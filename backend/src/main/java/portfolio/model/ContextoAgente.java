package portfolio.model;

import java.util.List;

/** Conocimiento autorizado que se entrega al modelo como contexto. */
public class ContextoAgente {

    private final String texto;
    private final List<String> fuentes;

    public ContextoAgente(String texto, List<String> fuentes) {
        this.texto = texto == null ? "" : texto;
        this.fuentes = fuentes == null ? List.of() : List.copyOf(fuentes);
    }

    public String getTexto() {
        return texto;
    }

    public List<String> getFuentes() {
        return fuentes;
    }
}
