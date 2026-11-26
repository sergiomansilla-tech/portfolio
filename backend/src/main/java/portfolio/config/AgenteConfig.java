package portfolio.config;

import java.util.function.Function;

/**
 * Configuracion segura del proveedor de IA. Lee exclusivamente variables de entorno:
 * - GEMINI_API_KEY (opcional; usa Google Gemini OpenAI-compatible, modelo por defecto
 *   {@value #GEMINI_MODELO_DEFECTO}, sobrescribible con GEMINI_MODEL / GEMINI_BASE_URL).
 * - XAI_API_KEY (opcional; usa xAI/Grok, modelo por defecto {@value #MODELO_DEFECTO},
 *   sobrescribible con XAI_MODEL / XAI_BASE_URL).
 * - AGENT_SIMULATED_MODE (solo "true" para pruebas locales sin API key; nunca se activa
 *   por defecto ni reemplaza una clave real).
 */
public final class AgenteConfig {

    public static final String BASE_URL_DEFECTO = "https://api.x.ai/v1";
    public static final String MODELO_DEFECTO = "grok-4.3";
    public static final String GEMINI_BASE_URL_DEFECTO = "https://generativelanguage.googleapis.com/v1beta/openai";
    public static final String GEMINI_MODELO_DEFECTO = "gemini-3.5-flash-lite";
    public static final int CONNECT_TIMEOUT_SEGUNDOS = 10;
    public static final int READ_TIMEOUT_SEGUNDOS = 45;

    private final String apiKey;
    private final String model;
    private final String baseUrl;
    private final int connectTimeoutSegundos;
    private final int readTimeoutSegundos;
    private final boolean modoSimulado;

    public AgenteConfig(String apiKey, String model, String baseUrl,
                        int connectTimeoutSegundos, int readTimeoutSegundos) {
        this(apiKey, model, baseUrl, connectTimeoutSegundos, readTimeoutSegundos, false);
    }

    public AgenteConfig(String apiKey, String model, String baseUrl,
                        int connectTimeoutSegundos, int readTimeoutSegundos, boolean modoSimulado) {
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.model = (model == null || model.isBlank()) ? MODELO_DEFECTO : model.trim();
        this.baseUrl = (baseUrl == null || baseUrl.isBlank() ? BASE_URL_DEFECTO : baseUrl.trim())
                .replaceAll("/+$", "");
        this.connectTimeoutSegundos = connectTimeoutSegundos;
        this.readTimeoutSegundos = readTimeoutSegundos;
        this.modoSimulado = modoSimulado;
    }

    public static AgenteConfig fromEnvironment() {
        return from(System::getenv);
    }

    public static AgenteConfig from(Function<String, String> env) {
        String sim = env.apply("AGENT_SIMULATED_MODE");
        boolean enCloudRun = !trim(env.apply("K_SERVICE")).isEmpty();
        boolean simulado = !enCloudRun && sim != null && "true".equalsIgnoreCase(sim.trim());

        String geminiKey = trim(env.apply("GEMINI_API_KEY"));
        if (!geminiKey.isEmpty()) {
            String modelo = trim(env.apply("GEMINI_MODEL"));
            String base = trim(env.apply("GEMINI_BASE_URL"));
            return new AgenteConfig(
                    geminiKey,
                    modelo.isEmpty() ? GEMINI_MODELO_DEFECTO : modelo,
                    base.isEmpty() ? GEMINI_BASE_URL_DEFECTO : base,
                    CONNECT_TIMEOUT_SEGUNDOS, READ_TIMEOUT_SEGUNDOS, simulado);
        }

        String xaiKey = trim(env.apply("XAI_API_KEY"));
        String xaiModel = trim(env.apply("XAI_MODEL"));
        String xaiBase = trim(env.apply("XAI_BASE_URL"));
        return new AgenteConfig(
                xaiKey,
                xaiModel.isEmpty() ? MODELO_DEFECTO : xaiModel,
                xaiBase.isEmpty() ? BASE_URL_DEFECTO : xaiBase,
                CONNECT_TIMEOUT_SEGUNDOS, READ_TIMEOUT_SEGUNDOS, simulado);
    }

    private static String trim(String valor) {
        return valor == null ? "" : valor.trim();
    }

    public boolean tieneApiKey() {
        return !apiKey.isEmpty();
    }

    public boolean tieneModelo() {
        return !model.isEmpty();
    }

    public boolean isConfigurado() {
        return tieneApiKey() && tieneModelo();
    }

    /** Solo activo si AGENT_SIMULATED_MODE=true y NO existe una API key real. */
    public boolean isModoSimulado() {
        return modoSimulado && !tieneApiKey();
    }

    public boolean isDisponible() {
        return isConfigurado() || isModoSimulado();
    }

    /** Uso exclusivo del cliente HTTP; nunca debe registrarse ni serializarse. */
    public String apiKeyParaProveedor() {
        return apiKey;
    }

    public String getModel() {
        return model;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public int getConnectTimeoutSegundos() {
        return connectTimeoutSegundos;
    }

    public int getReadTimeoutSegundos() {
        return readTimeoutSegundos;
    }

    @Override
    public String toString() {
        return "AgenteConfig{apiKey=" + (tieneApiKey() ? "***" : "(vacia)")
                + ", model=" + model + ", baseUrl=" + baseUrl
                + ", modoSimulado=" + isModoSimulado() + "}";
    }
}
