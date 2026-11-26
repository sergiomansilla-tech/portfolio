package portfolio.util;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ApiResponseTest {

    private final Gson gson = new Gson();

    @Test
    @DisplayName("ApiResponse.ok debe generar {ok: true, data: ...}")
    void testOkResponse() {
        ApiResponse<Map<String, String>> response = ApiResponse.ok(Map.of("nombre", "Sergio"));
        assertTrue(response.isOk());
        assertEquals("Sergio", response.getData().get("nombre"));

        String json = gson.toJson(response);
        JsonObject obj = JsonParser.parseString(json).getAsJsonObject();
        assertTrue(obj.get("ok").getAsBoolean());
        assertEquals("Sergio", obj.getAsJsonObject("data").get("nombre").getAsString());
        assertFalse(obj.has("error"));
    }

    @Test
    @DisplayName("ApiResponse.error debe generar {ok: false, error: ...}")
    void testErrorResponse() {
        ApiResponse<Void> response = ApiResponse.error("Recurso no encontrado");
        assertFalse(response.isOk());
        assertNull(response.getData());
        assertEquals("Recurso no encontrado", response.getError());

        String json = gson.toJson(response);
        JsonObject obj = JsonParser.parseString(json).getAsJsonObject();
        assertFalse(obj.get("ok").getAsBoolean());
        assertEquals("Recurso no encontrado", obj.get("error").getAsString());
    }
}
