package portfolio.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import portfolio.service.*;

public final class EndpointAuditor {

    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().setPrettyPrinting().create();

    private EndpointAuditor() {
    }

    public static void main(String[] args) {
        System.out.println("=================================================");
        System.out.println(" AUDITORÍA TÉCNICA DE LOS 7 ENDPOINTS DEL BACKEND");
        System.out.println("=================================================\n");

        auditEndpoint("GET /api/perfil", () -> {
            var data = new PerfilService().getPerfil();
            return new Result(200, ApiResponse.ok(data), 1, "perfil/principal");
        });

        auditEndpoint("GET /api/proyectos", () -> {
            var data = new ProyectoService().getProyectos();
            return new Result(200, ApiResponse.ok(data), data.size(), "Colección proyectos (filtrados por visible=true)");
        });

        auditEndpoint("GET /api/experiencias", () -> {
            var data = new ExperienciaService().getExperiencias();
            return new Result(200, ApiResponse.ok(data), data.size(),
                    "Colección experiencias (filtradas por visible=true, excluye ceramica-sp)");
        });

        auditEndpoint("GET /api/formacion", () -> {
            var data = new FormacionService().getFormacion();
            return new Result(200, ApiResponse.ok(data), 1, "formacion/analisis-de-sistemas");
        });

        auditEndpoint("GET /api/conocimientos", () -> {
            var data = new ConocimientoService().getConocimientos();
            return new Result(200, ApiResponse.ok(data), data.size(), "Colección conocimientos (filtrados por visible=true)");
        });

        auditEndpoint("GET /api/configuracion/agente", () -> {
            try {
                var data = new ConfiguracionService().getAgente();
                return new Result(200, ApiResponse.ok(data), 1, "cofiguracion/agente_ia");
            } catch (ResourceNotFoundException e) {
                // La coleccion real en Firestore se llama 'cofiguracion'
                return new Result(404, ApiResponse.error("No se pudo obtener la información"), 0,
                        "cofiguracion/agente_ia (colección real es cofiguracion)");
            }
        });

        auditEndpoint("GET /api/preguntas-frecuentes", () -> {
            var data = new PreguntaFrecuenteService().getPreguntas();
            return new Result(200, ApiResponse.ok(data), data.size(), "Colección preguntas_frecuentes (vacía por diseño)");
        });

        System.out.println("\n=================================================");
        System.out.println(" AUDITORÍA FINALIZADA");
        System.out.println("=================================================");
    }

    private static void auditEndpoint(String name, EndpointAction action) {
        System.out.println("-------------------------------------------------");
        System.out.println("ENDPOINT: " + name);
        try {
            Result res = action.execute();
            System.out.println("Código HTTP: " + res.status);
            System.out.println("Correspondencia Firestore: " + res.source);
            System.out.println("Cantidad de registros: " + res.count);
            System.out.println("JSON recibido:\n" + GSON.toJson(res.body));
        } catch (Exception ex) {
            System.err.println("Código HTTP: 500");
            System.err.println("Error capturado: " + ex.getClass().getName() + " - " + ex.getMessage());
            System.err.println("JSON recibido:\n" + GSON.toJson(ApiResponse.error("No se pudo obtener la información")));
        }
        System.out.println();
    }

    @FunctionalInterface
    interface EndpointAction {
        Result execute() throws Exception;
    }

    static class Result {
        final int status;
        final ApiResponse<?> body;
        final int count;
        final String source;

        Result(int status, ApiResponse<?> body, int count, String source) {
            this.status = status;
            this.body = body;
            this.count = count;
            this.source = source;
        }
    }
}
