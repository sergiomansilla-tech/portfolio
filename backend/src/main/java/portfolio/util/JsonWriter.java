package portfolio.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public final class JsonWriter {

    public static final String CACHE_NO_STORE = "no-store";
    public static final String CACHE_PUBLIC_API = "public, max-age=60, s-maxage=300";

    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();

    private JsonWriter() {
    }

    public static void write(HttpServletResponse response, int status, ApiResponse<?> body)
            throws IOException {
        write(response, status, body, CACHE_NO_STORE);
    }

    public static void writePublic(HttpServletResponse response, int status, ApiResponse<?> body)
            throws IOException {
        write(response, status, body, CACHE_PUBLIC_API);
    }

    private static void write(HttpServletResponse response, int status, ApiResponse<?> body,
                              String cacheControl) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=" + StandardCharsets.UTF_8.name());
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader("Cache-Control", cacheControl);
        response.getWriter().write(GSON.toJson(body));
    }
}
