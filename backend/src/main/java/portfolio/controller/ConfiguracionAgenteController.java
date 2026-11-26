package portfolio.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import portfolio.service.ConfiguracionService;
import portfolio.util.ApiErrorHandler;
import portfolio.util.ApiResponse;
import portfolio.util.JsonWriter;

import java.io.IOException;

@WebServlet(name = "ConfiguracionAgenteController", urlPatterns = "/api/configuracion/agente")
public class ConfiguracionAgenteController extends HttpServlet {

    private final ConfiguracionService service = new ConfiguracionService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            JsonWriter.writePublic(response, HttpServletResponse.SC_OK,
                    ApiResponse.ok(service.getAgente()));
        } catch (Exception exception) {
            ApiErrorHandler.handle(response, exception);
        }
    }
}
