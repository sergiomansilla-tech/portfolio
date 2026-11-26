package portfolio.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import portfolio.service.PerfilService;
import portfolio.util.ApiErrorHandler;
import portfolio.util.ApiResponse;
import portfolio.util.JsonWriter;

import java.io.IOException;

@WebServlet(name = "PerfilController", urlPatterns = "/api/perfil")
public class PerfilController extends HttpServlet {

    private final PerfilService service = new PerfilService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            JsonWriter.writePublic(response, HttpServletResponse.SC_OK,
                    ApiResponse.ok(service.getPerfil()));
        } catch (Exception exception) {
            ApiErrorHandler.handle(response, exception);
        }
    }
}
