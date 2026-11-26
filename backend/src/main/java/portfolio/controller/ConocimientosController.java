package portfolio.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import portfolio.service.ConocimientoService;
import portfolio.util.ApiErrorHandler;
import portfolio.util.ApiResponse;
import portfolio.util.JsonWriter;

import java.io.IOException;

@WebServlet(name = "ConocimientosController", urlPatterns = "/api/conocimientos")
public class ConocimientosController extends HttpServlet {

    private final ConocimientoService service = new ConocimientoService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            JsonWriter.writePublic(response, HttpServletResponse.SC_OK,
                    ApiResponse.ok(service.getConocimientos()));
        } catch (Exception exception) {
            ApiErrorHandler.handle(response, exception);
        }
    }
}
