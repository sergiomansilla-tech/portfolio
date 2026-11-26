package portfolio.model;

import java.util.Map;

/**
 * Ajustes internos del agente leidos de cofiguracion/agente_ia.
 * Nunca se serializan hacia el navegador.
 */
public final class AgenteAjustes {

    public static final double TEMPERATURA_DEFECTO = 0.4;
    public static final int MAX_TOKENS_DEFECTO = 700;
    private static final int MAX_TOKENS_MIN = 64;
    private static final int MAX_TOKENS_MAX = 1200;

    private final boolean activo;
    private final double temperatura;
    private final int maxTokens;
    private final boolean permitirPerfil;
    private final boolean permitirProyectos;
    private final boolean permitirTecnicas;
    private final boolean mostrarFuentes;

    public AgenteAjustes(boolean activo, double temperatura, int maxTokens, boolean permitirPerfil,
                         boolean permitirProyectos, boolean permitirTecnicas, boolean mostrarFuentes) {
        this.activo = activo;
        this.temperatura = Math.max(0.0, Math.min(1.0, temperatura));
        this.maxTokens = Math.max(MAX_TOKENS_MIN, Math.min(MAX_TOKENS_MAX, maxTokens));
        this.permitirPerfil = permitirPerfil;
        this.permitirProyectos = permitirProyectos;
        this.permitirTecnicas = permitirTecnicas;
        this.mostrarFuentes = mostrarFuentes;
    }

    public static AgenteAjustes porDefecto() {
        return new AgenteAjustes(true, TEMPERATURA_DEFECTO, MAX_TOKENS_DEFECTO, true, true, true, false);
    }

    public static AgenteAjustes desde(Map<String, Object> datos) {
        if (datos == null) {
            return porDefecto();
        }
        return new AgenteAjustes(
                bool(datos.get("activo"), true),
                numero(datos.get("temperatura"), TEMPERATURA_DEFECTO),
                (int) numero(datos.get("maxTokens"), MAX_TOKENS_DEFECTO),
                bool(datos.get("permitirConsultasPerfil"), true),
                bool(datos.get("permitirConsultasProyectos"), true),
                bool(datos.get("permitirConsultasTecnicas"), true),
                bool(datos.get("mostrarFuentes"), false));
    }

    private static boolean bool(Object valor, boolean defecto) {
        return valor instanceof Boolean ? (Boolean) valor : defecto;
    }

    private static double numero(Object valor, double defecto) {
        return valor instanceof Number ? ((Number) valor).doubleValue() : defecto;
    }

    public boolean isActivo() {
        return activo;
    }

    public double getTemperatura() {
        return temperatura;
    }

    public int getMaxTokens() {
        return maxTokens;
    }

    public boolean isPermitirPerfil() {
        return permitirPerfil;
    }

    public boolean isPermitirProyectos() {
        return permitirProyectos;
    }

    public boolean isPermitirTecnicas() {
        return permitirTecnicas;
    }

    public boolean isMostrarFuentes() {
        return mostrarFuentes;
    }
}
