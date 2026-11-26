package portfolio.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import portfolio.model.ChatResponse;
import portfolio.service.AgenteService;
import portfolio.util.ApiResponse;
import portfolio.util.ChatException;
import portfolio.util.JsonWriter;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/** POST /api/agente/chat. Solo POST; el resto de metodos responde 405 en JSON. */
@WebServlet(name = "AgenteChatController", urlPatterns = "/api/agente/chat")
public class AgenteChatController extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(AgenteChatController.class.getName());

    private final AgenteService service = AgenteService.createDefault();

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            if (!"POST".equals(request.getMethod())) {
                response.setHeader("Allow", "POST");
                JsonWriter.write(response, HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                        ApiResponse.error("Metodo no permitido. Usa POST."));
                return;
            }
            if (request.getContentLengthLong() > AgenteService.MAX_CUERPO) {
                throw new ChatException(413, "La solicitud es demasiado grande.");
            }
            request.setCharacterEncoding("UTF-8");
            String cuerpo = leerCuerpo(request);
            ChatResponse respuesta = service.chatear(request.getContentType(), cuerpo, request.getRemoteAddr());
            JsonWriter.write(response, HttpServletResponse.SC_OK, ApiResponse.ok(respuesta));
        } catch (ChatException exception) {
            JsonWriter.write(response, exception.getStatus(), ApiResponse.error(exception.getMessage()));
        } catch (Exception exception) {
            LOG.log(Level.SEVERE, "Error inesperado en el chat: {0}", exception.getClass().getSimpleName());
            JsonWriter.write(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    ApiResponse.error("No se pudo procesar la solicitud."));
        }
    }

    private static String leerCuerpo(HttpServletRequest request) throws IOException, ChatException {
        StringBuilder sb = new StringBuilder();
        char[] buffer = new char[2048];
        try (BufferedReader reader = request.getReader()) {
            int leidos;
            while ((leidos = reader.read(buffer)) != -1) {
                sb.append(buffer, 0, leidos);
                if (sb.length() > AgenteService.MAX_CUERPO) {
                    throw new ChatException(413, "La solicitud es demasiado grande.");
                }
            }
        }
        return sb.toString();
    }
}
