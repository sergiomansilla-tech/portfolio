package portfolio.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public final class JsonWriter {

    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();

    private JsonWriter() {
    }

    public static void write(HttpServletResponse response, int status, ApiResponse<?> body)
            throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=" + StandardCharsets.UTF_8.name());
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader("Cache-Control", "no-store");
        response.getWriter().write(GSON.toJson(body));
    }
}
