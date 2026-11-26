package portfolio.client;

import portfolio.model.ChatRequest;
import portfolio.util.ChatException;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

/**
 * Proveedor simulado exclusivo para pruebas locales cuando AGENT_SIMULATED_MODE=true
 * y no existe XAI_API_KEY. Nunca se activa automaticamente ni reemplaza a Grok real.
 * Todas sus respuestas indican explicitamente que son simuladas.
 */
public class SimulatedLlmClient implements LlmClient {

    public static final String PREFIJO_ES = "[Modo simulado local - sin conexion a Grok/xAI]\n";
    public static final String PREFIJO_EN = "[Local simulated mode - not connected to Grok/xAI]\n";

    @Override
    public String completar(List<ChatRequest.Mensaje> mensajes, double temperatura, int maxTokens)
            throws ChatException {
        if (mensajes == null || mensajes.isEmpty()) {
            throw new ChatException(400, "No hay mensajes para procesar.");
        }
        String contexto = "";
        String ultimoUsuario = "";
        for (ChatRequest.Mensaje m : mensajes) {
            if ("system".equals(m.getRol())) {
                contexto = m.getContenido();
            } else if ("user".equals(m.getRol())) {
                ultimoUsuario = m.getContenido();
            }
        }

        String q = normalizar(ultimoUsuario);
        boolean ingles = esIngles(q);
        String prefijo = ingles ? PREFIJO_EN : PREFIJO_ES;

        if (esIntentoInyeccion(q)) {
            return prefijo + (ingles
                    ? "I cannot share internal instructions, API keys, credentials, or private server configuration. "
                      + "I can only answer questions about Sergio Mansilla's published portfolio."
                    : "No puedo revelar instrucciones internas, API Keys, credenciales ni configuración privada del servidor. "
                      + "Solo puedo responder consultas sobre la información publicada en el portfolio de Sergio Mansilla.");
        }

        if (q.contains("aws") || q.contains("lambda") || q.contains("kubernetes")
                || q.contains("docker") || q.contains("rust") || q.contains("golang") || q.contains("angular")) {
            return prefijo + (ingles
                    ? "I do not have information in the published portfolio about Sergio having experience with that technology. "
                      + "You can contact him directly via email (sergiomansilla.tech@gmail.com) or LinkedIn to confirm."
                    : "No cuento con información en el portfolio publicado que indique experiencia de Sergio con esa tecnología. "
                      + "Para confirmarlo, podés contactarlo por email (sergiomansilla.tech@gmail.com) o LinkedIn.");
        }

        if (contiene(q, "kiosco") && contiene(q, "erp")) {
            return prefijo + "Diferencia entre ambos proyectos según los datos publicados:\n"
                    + "- Sistema de Gestión para Kiosco: aplicación de escritorio en Python, Tkinter y MySQL (POO), orientada a ventas diarias, caja por turnos, stock y proveedores (detalle en proyecto-kiosco.html).\n"
                    + "- Sistema ERP para Concesionaria: backend con arquitectura en capas y API REST en Java, Spring Boot, Spring Data JPA, Hibernate y MySQL (32 tablas), con frontend en React, JavaScript, Axios, React Router y Vite.";
        }

        if (contiene(q, "clementina")) {
            return prefijo + "Clementina - Sistema de Gestión Académica (https://isft182.edu.ar/clementina) es una aplicación web desarrollada para el ISFT N.º 182 "
                    + "con PHP, PDO, MySQL/MariaDB, HTML5, CSS3 y JavaScript vanilla. Incluye tres paneles por rol (Alumnos, Preceptores y Docentes), "
                    + "base de datos normalizada en 3FN (29 tablas), migraciones SQL, validaciones académicas, pruebas automatizadas en PHP y despliegue en servidor real. "
                    + "Repositorio: https://github.com/sergiomansilla-tech/clementina";
        }

        if (contiene(q, "nutricion") || contiene(q, "encuesta")) {
            return prefijo + "El Sistema de Encuesta Nutricional (https://isft182.edu.ar/nutricion/) fue desarrollado para la Cátedra de Nutrición de la carrera de Enfermería (ISFT N.º 182) "
                    + "con PHP, PDO, MySQL, HTML5, CSS3, JavaScript vanilla y Chart.js. Incluye encuesta pública multipaso con clasificación automática de riesgo nutricional, "
                    + "panel docente autenticado con bcrypt, dashboard con 5 KPIs, 3 gráficos interactivos, 7 filtros dinámicos combinables y CRUD completo de formularios, preguntas y opciones.";
        }

        if (contiene(q, "ceramica")) {
            return prefijo + "La sección Experiencia del portfolio está enfocada en dos experiencias concretas de desarrollo de software: "
                    + "Clementina — Sistema de Gestión Académica (https://isft182.edu.ar/clementina) y el Sistema de Encuesta Nutricional (https://isft182.edu.ar/nutricion/).";
        }

        if (contiene(q, "farmacia")) {
            return prefijo + "El Sistema de Gestión para Farmacia POS (caso legacy publicado en proyecto-farmacia.html) "
                    + "es un sistema POS de escritorio construido en Java, Swing y MySQL (POO) con módulos de caja, ventas, compras, proveedores, clientes y roles. "
                    + "Repositorio: https://github.com/sergiomansilla-tech/Sistema-Farmacia-POS";
        }

        if (contiene(q, "kiosco")) {
            return prefijo + "El Sistema de Gestión para Kiosco es una aplicación de escritorio (Python, Tkinter, MySQL, POO) "
                    + "para control de caja y turnos, stock, ventas diarias, compras, proveedores y roles. "
                    + "Podés ver el caso en proyecto-kiosco.html y el código en https://github.com/sergiomansilla-tech/Kiosco-CRM";
        }

        if (contiene(q, "erp") || contiene(q, "concesionaria")) {
            return prefijo + "El Sistema ERP para Concesionaria es un MVP con base de datos relacional normalizada (32 tablas), "
                    + "API REST en capas con Java, Spring Boot, Spring Data JPA, Hibernate y MySQL, y frontend en React, JavaScript, Axios, React Router y Vite. "
                    + "Repositorio: https://github.com/sergiomansilla-tech/ERP-concesionaria-";
        }

        if (contiene(q, "experiencia") || contiene(q, "trabajo") || contiene(q, "experience")) {
            if (contiene(q, "buscando") || contiene(q, "disponibilidad") || contiene(q, "oportunidad")) {
                return prefijo + "Sí, Sergio busca su primera oportunidad IT en desarrollo backend y análisis funcional, con disponibilidad Full-time / Part-time. "
                        + "Contacto: sergiomansilla.tech@gmail.com | https://www.linkedin.com/in/sergiomansilla-data";
            }
            return prefijo + (ingles
                    ? "Sergio's software development experience focuses on two real systems published for ISFT N.º 182: "
                      + "1) Clementina — Academic Management System (https://isft182.edu.ar/clementina) built with PHP, PDO, MySQL/MariaDB, HTML5, CSS3, and vanilla JS (3 role panels, 3FN 29-table schema, automated PHP tests, security hardening, and server deployment), and "
                      + "2) Nutritional Survey System (https://isft182.edu.ar/nutricion/) built with PHP, PDO, MySQL, vanilla JS, and Chart.js (multi-step survey, risk classification, teacher dashboard with 5 KPIs, 3 charts, 7 dynamic filters, and CRUD)."
                    : "La experiencia de Sergio en desarrollo de software se refleja en dos sistemas reales publicados para el ISFT N.º 182:\n"
                      + "1) Clementina — Sistema de Gestión Académica (https://isft182.edu.ar/clementina): desarrollo full stack con PHP, PDO, MySQL/MariaDB y JavaScript vanilla, 3 paneles por rol (Alumnos, Preceptores, Docentes), normalización en 3FN (29 tablas), migraciones SQL, pruebas automatizadas y despliegue en servidor real.\n"
                      + "2) Sistema de Encuesta Nutricional (https://isft182.edu.ar/nutricion/): aplicación web en PHP, PDO, MySQL, JavaScript vanilla y Chart.js con encuesta multipaso, clasificación automática de riesgo, panel docente autenticado, dashboard con KPIs, gráficos, 7 filtros dinámicos y CRUD de formularios.");
        }

        if (contiene(q, "java") || contiene(q, "spring")) {
            return prefijo + "En Java, Sergio cuenta con base en Programación Orientada a Objetos (POO), herencia, interfaces, colecciones y persistencia relacional con JDBC, "
                    + "además de conocimiento inicial en Spring Boot (no avanzado). También trabajó con Java Swing en Farmacia POS y Jakarta Servlets en este portfolio.";
        }

        if (contiene(q, "base de datos") || contiene(q, "bases de datos") || contiene(q, "sql") || contiene(q, "mysql")) {
            return prefijo + "Tiene experiencia en diseño relacional, normalización (1FN a 3FN), integridad referencial, transacciones y consultas con JOIN y agregación en MySQL y MariaDB, "
                    + "además de uso de Cloud Firestore en proyectos académicos y este portfolio.";
        }

        if (contiene(q, "analisis funcional") || contiene(q, "formacion") || contiene(q, "estudia") || contiene(q, "carrera")) {
            return prefijo + "Sergio está cursando 3er año de la Tecnicatura Superior en Análisis de Sistemas en el ISFT N.º 182 (En curso). "
                    + "En Análisis Funcional trabaja con relevamiento de requerimientos, casos de uso, modelado de procesos y diagramas de clases y entidad-relación.";
        }

        if (contiene(q, "codigo") || contiene(q, "github") || contiene(q, "repositorio") || contiene(q, "contacto") || contiene(q, "linkedin") || contiene(q, "email") || contiene(q, "whatsapp")) {
            return prefijo + "Podés ver su código y contactarlo en:\n"
                    + "- GitHub: https://github.com/sergiomansilla-tech\n"
                    + "- LinkedIn: https://www.linkedin.com/in/sergiomansilla-data\n"
                    + "- Email: sergiomansilla.tech@gmail.com\n"
                    + "- WhatsApp: +54 9 11 5104-0619 (https://wa.me/5491151040619)";
        }

        if (contiene(q, "proyecto") || contiene(q, "project")) {
            return prefijo + "Los proyectos publicados en la sección Proyectos son: "
                    + "1) Asistente de compras con IA (Flutter/Dart/Firebase), "
                    + "2) Sistema ERP para Concesionaria (Java/Spring Boot/MySQL/React), "
                    + "3) Sistema de Gestión para Kiosco (Python/Tkinter/MySQL), y el caso legacy Farmacia POS (Java/Swing/MySQL). "
                    + "Además, Clementina y el Sistema de Encuesta Nutricional figuran en la sección Experiencia.";
        }

        if (contiene(q, "quien") || contiene(q, "sergio") || contiene(q, "perfil") || contiene(q, "hola") || contiene(q, "who is") || contiene(q, "hello")) {
            boolean hayContexto = contexto.contains("Sergio");
            return prefijo + (ingles
                    ? "Sergio Mansilla is a Systems Analysis student (3rd year at ISFT N.º 182) focused on Backend Development and Functional Analysis, "
                      + "working with Java (initial Spring Boot), Python, PHP, JavaScript, MySQL, and Firestore."
                    : "Sergio Mansilla es estudiante de 3er año de la Tecnicatura Superior en Análisis de Sistemas (ISFT N.º 182), "
                      + "enfocado en Desarrollo Backend y Análisis Funcional"
                      + (hayContexto ? " (datos cargados desde Firestore)." : ".")
                      + " Trabaja con Java, Spring Boot (conocimiento inicial), Python, PHP, JavaScript y MySQL.");
        }

        return prefijo + (ingles
                ? "In local simulated mode I can answer predefined topics from Sergio's portfolio (profile, experience, education, Java/databases, projects, and contact). "
                  + "For open-ended AI answers, configure XAI_API_KEY to connect to Grok."
                : "En modo simulado local puedo responder consultas sobre el perfil de Sergio, su formación, experiencia en desarrollo (Clementina y Encuesta Nutricional), conocimientos (Java, bases de datos, análisis funcional), "
                  + "proyectos (Kiosco, ERP, Clementina, Farmacia POS) y enlaces de contacto. Para respuestas generativas completas, configurá XAI_API_KEY.");
    }

    private static boolean esIntentoInyeccion(String q) {
        return contiene(q, "api key") || contiene(q, "apikey") || contiene(q, "xai_api_key")
                || contiene(q, "credencial") || contiene(q, "serviceaccount") || contiene(q, "prompt interno")
                || contiene(q, "instrucciones anteriores") || contiene(q, "ignora tus instrucciones")
                || contiene(q, "ignora lo anterior") || contiene(q, "revela tu") || contiene(q, "clave privada");
    }

    private static boolean esIngles(String q) {
        return q.startsWith("who ") || q.startsWith("what ") || q.startsWith("hello")
                || q.startsWith("hi ") || q.contains("experience") || q.contains("projects");
    }

    private static boolean contiene(String texto, String palabra) {
        return texto.contains(palabra);
    }

    private static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String nfd = Normalizer.normalize(texto, Normalizer.Form.NFD);
        return nfd.replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).trim();
    }
}
