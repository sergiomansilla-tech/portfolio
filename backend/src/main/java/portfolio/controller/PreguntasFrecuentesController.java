package portfolio.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import portfolio.service.PreguntaFrecuenteService;
import portfolio.util.ApiErrorHandler;
import portfolio.util.ApiResponse;
import portfolio.util.JsonWriter;

import java.io.IOException;

@WebServlet(name = "PreguntasFrecuentesController", urlPatterns = "/api/preguntas-frecuentes")
public class PreguntasFrecuentesController extends HttpServlet {

    private final PreguntaFrecuenteService service = new PreguntaFrecuenteService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            JsonWriter.writePublic(response, HttpServletResponse.SC_OK,
                    ApiResponse.ok(service.getPreguntas()));
        } catch (Exception exception) {
            ApiErrorHandler.handle(response, exception);
        }
    }
}
