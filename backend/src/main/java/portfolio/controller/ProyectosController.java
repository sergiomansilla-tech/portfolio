package portfolio.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import portfolio.service.ProyectoService;
import portfolio.util.ApiErrorHandler;
import portfolio.util.ApiResponse;
import portfolio.util.JsonWriter;

import java.io.IOException;

@WebServlet(name = "ProyectosController", urlPatterns = "/api/proyectos")
public class ProyectosController extends HttpServlet {

    private final ProyectoService service = new ProyectoService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            JsonWriter.writePublic(response, HttpServletResponse.SC_OK,
                    ApiResponse.ok(service.getProyectos()));
        } catch (Exception exception) {
            ApiErrorHandler.handle(response, exception);
        }
    }
}
