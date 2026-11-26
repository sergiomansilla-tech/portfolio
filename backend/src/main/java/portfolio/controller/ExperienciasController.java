package portfolio.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import portfolio.service.ExperienciaService;
import portfolio.util.ApiErrorHandler;
import portfolio.util.ApiResponse;
import portfolio.util.JsonWriter;

import java.io.IOException;

@WebServlet(name = "ExperienciasController", urlPatterns = "/api/experiencias")
public class ExperienciasController extends HttpServlet {

    private final ExperienciaService service = new ExperienciaService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            JsonWriter.writePublic(response, HttpServletResponse.SC_OK,
                    ApiResponse.ok(service.getExperiencias()));
        } catch (Exception exception) {
            ApiErrorHandler.handle(response, exception);
        }
    }
}
