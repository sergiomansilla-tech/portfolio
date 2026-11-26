package portfolio.model;

import java.util.LinkedHashMap;
import java.util.Map;

public class ConfiguracionAgente {

    private final boolean disponible;
    private final Map<String, Object> publico;

    public ConfiguracionAgente(boolean disponible, Map<String, Object> publico) {
        this.disponible = disponible;
        this.publico = publico == null ? new LinkedHashMap<>() : publico;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public Map<String, Object> getPublico() {
        return publico;
    }
}
