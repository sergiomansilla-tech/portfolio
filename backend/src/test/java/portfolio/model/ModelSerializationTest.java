package portfolio.model;

import com.google.cloud.Timestamp;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ModelSerializationTest {

    private final Gson gson = new Gson();

    @Test
    @DisplayName("Perfil debe serializarse correctamente con todos sus campos sin errores con valores nulos")
    void testPerfilSerialization() {
        Perfil perfil = new Perfil();
        perfil.setId("principal");
        perfil.setNombre("Sergio");
        perfil.setApellido("Mansilla");
        perfil.setTituloProfesional("Analista de Sistemas");
        perfil.setEspecialidad("Desarrollo Backend y Análisis Funcional");
        perfil.setActivo(true);
        perfil.setActualizadoEn(Timestamp.ofTimeSecondsAndNanos(1700000000L, 0));

        String json = gson.toJson(perfil);
        JsonObject obj = JsonParser.parseString(json).getAsJsonObject();

        assertEquals("principal", obj.get("id").getAsString());
        assertEquals("Sergio", obj.get("nombre").getAsString());
        assertEquals("Analista de Sistemas", obj.get("tituloProfesional").getAsString());
        assertTrue(obj.get("activo").getAsBoolean());
        assertTrue(obj.has("actualizadoEn"));
        assertEquals(1700000000L, obj.getAsJsonObject("actualizadoEn").get("seconds").getAsLong());
    }

    @Test
    @DisplayName("Proyecto debe serializar listas de tecnologías y funcionalidades adecuadamente")
    void testProyectoSerialization() {
        Proyecto proyecto = new Proyecto();
        proyecto.setId("erp-concesionaria");
        proyecto.setNombre("Sistema ERP para Concesionaria");
        proyecto.setTecnologias(List.of("Java", "Spring Boot", "MySQL", "React"));
        proyecto.setFuncionalidades(List.of("Gestión de vehículos por VIN", "Control de caja"));
        proyecto.setVisible(true);
        proyecto.setOrden(2L);

        String json = gson.toJson(proyecto);
        JsonObject obj = JsonParser.parseString(json).getAsJsonObject();

        assertEquals("erp-concesionaria", obj.get("id").getAsString());
        assertEquals(4, obj.getAsJsonArray("tecnologias").size());
        assertEquals("Java", obj.getAsJsonArray("tecnologias").get(0).getAsString());
        assertEquals(2L, obj.get("orden").getAsLong());
        assertTrue(obj.get("visible").getAsBoolean());
    }

    @Test
    @DisplayName("Experiencia debe serializar url, timestamps, responsabilidades y tecnologías compatibles con el frontend")
    void testExperienciaSerialization() {
        Experiencia exp = new Experiencia();
        exp.setId("clementina");
        exp.setEmpresa("ISFT N.º 182 — Clementina");
        exp.setPuesto("Desarrollador Web Full Stack");
        exp.setModalidad("Desarrollo de Software");
        exp.setActualmente("Publicado");
        exp.setUrl("https://isft182.edu.ar/clementina");
        exp.setFechaInicio(Timestamp.ofTimeSecondsAndNanos(1726617600L, 0));
        exp.setFechaFin(Timestamp.ofTimeSecondsAndNanos(1732060800L, 0));
        exp.setResponsabilidades(List.of("Normalización de base de datos en 3FN", "Desarrollo de paneles por rol"));
        exp.setTecnologias(List.of("PHP", "PDO", "MySQL", "JavaScript"));

        String json = gson.toJson(exp);
        JsonObject obj = JsonParser.parseString(json).getAsJsonObject();

        assertEquals("Desarrollador Web Full Stack", obj.get("puesto").getAsString());
        assertEquals("https://isft182.edu.ar/clementina", obj.get("url").getAsString());
        assertEquals(1726617600L, obj.getAsJsonObject("fechaInicio").get("seconds").getAsLong());
        assertEquals(1732060800L, obj.getAsJsonObject("fechaFin").get("seconds").getAsLong());
        assertEquals(2, obj.getAsJsonArray("responsabilidades").size());
        assertEquals(4, obj.getAsJsonArray("tecnologias").size());
    }

    @Test
    @DisplayName("Formación debe manejar fechaFin nula sin lanzar excepciones al serializar")
    void testFormacionSerialization() {
        Formacion formacion = new Formacion();
        formacion.setId("analisis-de-sistemas");
        formacion.setNombre("Tecnicatura Superior en Análisis de Sistemas");
        formacion.setEstado("En curso");
        formacion.setActualmente(true);
        formacion.setFechaInicio(Timestamp.ofTimeSecondsAndNanos(1709521200L, 0));
        formacion.setFechaFin(null);

        String json = gson.toJson(formacion);
        JsonObject obj = JsonParser.parseString(json).getAsJsonObject();

        assertEquals("En curso", obj.get("estado").getAsString());
        assertTrue(obj.get("actualmente").getAsBoolean());
        assertFalse(obj.has("fechaFin")); // Gson omits null fields by default
    }
}
