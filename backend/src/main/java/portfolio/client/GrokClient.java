package portfolio.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import portfolio.config.AgenteConfig;
import portfolio.model.ChatRequest;
import portfolio.util.ChatException;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.logging.Logger;

/**
 * Cliente de la API Chat Completions de xAI (compatible con el formato OpenAI):
 * POST {base}/chat/completions con "Authorization: Bearer".
 * Nunca registra la API Key, los mensajes del visitante ni el cuerpo de la respuesta.
 */
public class GrokClient implements LlmClient {

    private static final Logger LOG = Logger.getLogger(GrokClient.class.getName());
    private static final int MAX_RESPUESTA_CARACTERES = 4000;

    /** Resultado minimo de una llamada HTTP. */
    public static final class Respuesta {
        private final int status;
        private final String cuerpo;

        public Respuesta(int status, String cuerpo) {
            this.status = status;
            this.cuerpo = cuerpo == null ? "" : cuerpo;
        }

        public int getStatus() {
            return status;
        }

        public String getCuerpo() {
            return cuerpo;
        }
    }

    /** Transporte HTTP inyectable. */
    public interface Transport {
        Respuesta enviar(String url, String bearer, String jsonBody, Duration timeout)
                throws IOException, InterruptedException;
    }

    private final AgenteConfig config;
    private final Transport transport;

    public GrokClient(AgenteConfig config) {
        this(config, transportePorDefecto(config));
    }

    public GrokClient(AgenteConfig config, Transport transport) {
        this.config = config;
        this.transport = transport;
    }

    private static Transport transportePorDefecto(AgenteConfig config) {
        HttpClient http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(config.getConnectTimeoutSegundos()))
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
        return (url, bearer, body, timeout) -> {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .timeout(timeout)
                    .header("Authorization", "Bearer " + bearer)
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                    .build();
            HttpResponse<String> response = http.send(request,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            return new Respuesta(response.statusCode(), response.body());
        };
    }

    @Override
    public String completar(List<ChatRequest.Mensaje> mensajes, double temperatura, int maxTokens)
            throws ChatException {
        if (!config.isConfigurado()) {
            throw new ChatException(503, "El asistente todavia no esta configurado en el servidor.");
        }

        JsonObject body = new JsonObject();
        body.addProperty("model", config.getModel());
        body.addProperty("temperature", temperatura);
        body.addProperty("max_completion_tokens", maxTokens);
        body.addProperty("stream", false);
        JsonArray array = new JsonArray();
        for (ChatRequest.Mensaje mensaje : mensajes) {
            JsonObject item = new JsonObject();
            item.addProperty("role", mensaje.getRol());
            item.addProperty("content", mensaje.getContenido());
            array.add(item);
        }
        body.add("messages", array);

        Respuesta respuesta;
        try {
            respuesta = transport.enviar(config.getBaseUrl() + "/chat/completions",
                    config.apiKeyParaProveedor(), body.toString(),
                    Duration.ofSeconds(config.getReadTimeoutSegundos()));
        } catch (HttpTimeoutException exception) {
            LOG.warning("Timeout al consultar al proveedor de IA");
            throw new ChatException(504, "El asistente tardo demasiado en responder. Intenta nuevamente.", exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new ChatException(502, "No se pudo contactar al proveedor de IA.", exception);
        } catch (IOException exception) {
            LOG.warning("Error de red con el proveedor de IA: " + exception.getClass().getSimpleName());
            throw new ChatException(502, "No se pudo contactar al proveedor de IA.", exception);
        }

        int status = respuesta.getStatus();
        if (status == 401 || status == 403) {
            LOG.severe("El proveedor de IA rechazo la credencial (HTTP " + status + ")");
            throw new ChatException(502, "El proveedor de IA no esta disponible en este momento.");
        }
        if (status == 429) {
            LOG.warning("El proveedor de IA aplico limite de solicitudes (HTTP 429)");
            throw new ChatException(503, "El asistente esta saturado. Intenta de nuevo en unos instantes.");
        }
        if (status < 200 || status >= 300) {
            LOG.warning("Respuesta no exitosa del proveedor de IA (HTTP " + status + ")");
            throw new ChatException(502, "El proveedor de IA devolvio un error. Intenta nuevamente.");
        }
        return extraerTexto(respuesta.getCuerpo());
    }

    static String extraerTexto(String cuerpo) throws ChatException {
        try {
            JsonElement raiz = JsonParser.parseString(cuerpo);
            JsonArray choices = raiz.getAsJsonObject().getAsJsonArray("choices");
            String texto = choices.get(0).getAsJsonObject()
                    .getAsJsonObject("message").get("content").getAsString().trim();
            if (texto.isEmpty()) {
                throw new ChatException(502, "El asistente no devolvio una respuesta.");
            }
            return texto.length() > MAX_RESPUESTA_CARACTERES
                    ? texto.substring(0, MAX_RESPUESTA_CARACTERES) : texto;
        } catch (ChatException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            LOG.warning("Respuesta del proveedor de IA con formato inesperado");
            throw new ChatException(502, "El proveedor de IA devolvio una respuesta inesperada.", exception);
        }
    }
}
