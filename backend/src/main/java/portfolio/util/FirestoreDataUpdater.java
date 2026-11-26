package portfolio.util;

import com.google.cloud.Timestamp;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.FieldValue;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.SetOptions;
import portfolio.config.FirebaseConfig;

import java.io.File;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Utilidad controlada para poblar exclusivamente los documentos aprobados en Firestore.
 * Aplica verificación estricta de seguridad: detiene la ejecución si no hay una credencial
 * configurada fuera del repositorio mediante GOOGLE_APPLICATION_CREDENTIALS, o si apunta
 * a la clave comprometida expuesta en el historial/raíz.
 */
public final class FirestoreDataUpdater {

    private static final String COMPROMISED_KEY_NAME = "portfolio-c61bb-firebase-adminsdk-fbsvc-1c42ac37e3.json";

    private FirestoreDataUpdater() {
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=== Verificación de seguridad previa a escritura en Firestore ===");
        String credEnv = System.getenv("GOOGLE_APPLICATION_CREDENTIALS");

        if (credEnv == null || credEnv.isBlank()) {
            System.err.println("BLOQUEO DE SEGURIDAD: Falta la variable de entorno GOOGLE_APPLICATION_CREDENTIALS.");
            System.err.println("No se puede conectar a Firestore sin una credencial nueva fuera del repositorio.");
            System.exit(101);
            return;
        }

        File credFile = new File(credEnv);
        if (!credFile.exists()) {
            System.err.println("BLOQUEO DE SEGURIDAD: El archivo de credencial especificado no existe: " + credEnv);
            System.exit(102);
            return;
        }

        if (credFile.getName().contains(COMPROMISED_KEY_NAME) || credEnv.contains(COMPROMISED_KEY_NAME)) {
            System.err.println("BLOQUEO DE SEGURIDAD: La credencial configurada corresponde a la clave que fue expuesta.");
            System.err.println("Debe revocarse en Firebase Console y sustituirse por una clave nueva no comprometida.");
            System.exit(103);
            return;
        }

        System.out.println("Credencial válida verificada fuera del repositorio: " + credFile.getName());
        Firestore db = FirebaseConfig.getFirestore();

        System.out.println("\n--- 1. Actualizando perfil/principal ---");
        actualizarPerfil(db);

        System.out.println("\n--- 2. Actualizando experiencias/ceramica-sp ---");
        actualizarExperiencia(db);

        System.out.println("\n--- 3. Actualizando formacion/analisis-de-sistemas ---");
        actualizarFormacion(db);

        System.out.println("\n--- 4. Actualizando proyectos/* (5 documentos existentes) ---");
        actualizarProyectos(db);

        System.out.println("\n--- 5. Actualizando conocimientos/* (5 documentos existentes) ---");
        actualizarConocimientos(db);

        System.out.println("\n=== Actualización en Firestore completada exitosamente ===");
    }

    private static void actualizarPerfil(Firestore db) throws Exception {
        DocumentReference docRef = db.collection("perfil").document("principal");
        DocumentSnapshot snap = docRef.get().get();
        if (!snap.exists()) {
            System.err.println("ADVERTENCIA: perfil/principal no existe en Firestore.");
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("tituloProfesional", "Analista de Sistemas");
        data.put("especialidad", "Desarrollo Backend y Análisis Funcional");
        data.put("presentacion", "Construyo sistemas útiles, escalables y pensados para resolver problemas reales.");
        data.put("sobreMi", "Soy Sergio Mansilla, estudiante de Análisis de Sistemas enfocado en backend. Trabajo con Java, Python, MySQL, Spring Boot y PHP para desarrollar aplicaciones con lógica clara, datos bien organizados y una mirada orientada al negocio.");
        data.put("objetivoProfesional", "Me enfoco en lógica de negocio, bases de datos y sistemas de gestión. Busco mi primera experiencia IT para aportar criterio técnico, compromiso y ganas de aprender rápido en un entorno dinámico.");
        data.put("estadoAcademico", "Cursando 3er año de la Tecnicatura en Análisis de Sistemas");
        data.put("disponibilidad", "Full-time / Part-time");
        data.put("ubicacion", "Buenos Aires, Argentina");
        data.put("email", "sergiomansilla.tech@gmail.com");
        data.put("github", "https://github.com/sergiorc182");
        data.put("linkedin", "https://www.linkedin.com/in/sergiomansilla-data");
        data.put("activo", true);
        data.put("actualizadoEn", Timestamp.now());

        docRef.set(data, SetOptions.merge()).get();
        System.out.println("  perfil/principal actualizado correctamente.");
    }

    private static void actualizarExperiencia(Firestore db) throws Exception {
        DocumentReference docRef = db.collection("experiencias").document("ceramica-sp");
        DocumentSnapshot snap = docRef.get().get();
        if (!snap.exists()) {
            System.err.println("ADVERTENCIA: experiencias/ceramica-sp no existe.");
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("empresa", "Cerámica S&P");
        data.put("puesto", "Analista de datos");
        data.put("modalidad", "Pasantía");
        data.put("tipo", "Pasantía");
        data.put("descripcion", "Experiencia laboral en análisis y mantenimiento de procesos, soporte a producto y desarrollo web.");
        data.put("actualmente", "Finalizado");
        data.put("responsabilidades", Arrays.asList(
                "Desarrollo de funcionalidades web",
                "Mantenimiento de código",
                "Optimización de procesos",
                "Colaboración con diseño y producto"
        ));
        data.put("logros", List.of());
        data.put("tecnologias", List.of());
        data.put("orden", 1L);
        data.put("visible", true);

        docRef.set(data, SetOptions.merge()).get();
        System.out.println("  experiencias/ceramica-sp actualizado correctamente.");
    }

    private static void actualizarFormacion(Firestore db) throws Exception {
        DocumentReference docRef = db.collection("formacion").document("analisis-de-sistemas");
        DocumentSnapshot snap = docRef.get().get();
        if (!snap.exists()) {
            System.err.println("ADVERTENCIA: formacion/analisis-de-sistemas no existe.");
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("nombre", "Tecnicatura Superior en Análisis de Sistemas");
        data.put("institucion", "Instituto Superior de Formación Técnica N.º 182");
        data.put("tipo", "Tecnicatura");
        data.put("nivel", "3er año");
        data.put("estado", "En curso");
        data.put("descripcion", "Formación técnica orientada al análisis funcional, modelado de bases de datos, algoritmos, programación estructurada y orientada a objetos.");
        data.put("actualmente", true);
        data.put("fechaFin", null);
        data.put("conocimientos", Arrays.asList(
                "Análisis de Sistemas",
                "Modelado de Bases de Datos",
                "POO",
                "Estructuras de Datos",
                "Metodologías de Desarrollo"
        ));
        data.put("certificadoUrl", "");
        data.put("orden", 1L);
        data.put("visible", true);

        docRef.set(data, SetOptions.merge()).get();
        System.out.println("  formacion/analisis-de-sistemas actualizado correctamente.");
    }

    private static void actualizarProyectos(Firestore db) throws Exception {
        // 1. asistente-compras-ia
        DocumentReference p1 = db.collection("proyectos").document("asistente-compras-ia");
        Map<String, Object> d1 = new HashMap<>();
        d1.put("nombre", "Asistente de compras con IA");
        d1.put("descripcionCorta", "Aplicación móvil para asistencia y consulta de productos con catálogo y persistencia en la nube.");
        d1.put("problema", "Facilitar la búsqueda y consulta de productos tecnológicos y electrodomésticos desde dispositivos móviles.");
        d1.put("solucion", "Aplicación móvil con catálogo de productos, persistencia en Cloud Firestore y autenticación de usuarios.");
        d1.put("categoria", "Mobile / Cloud");
        d1.put("estado", "En desarrollo");
        d1.put("tecnologias", Arrays.asList("Flutter", "Dart", "Firebase", "Cloud Firestore", "Firebase Auth"));
        d1.put("funcionalidades", Arrays.asList(
                "Autenticación de usuarios",
                "Catálogo dinámico de productos",
                "Persistencia en Cloud Firestore",
                "Interfaz móvil interactiva"
        ));
        d1.put("githubUrl", "");
        d1.put("orden", 1L);
        d1.put("destacado", true);
        d1.put("visible", true);
        d1.put("actualizadoEn", Timestamp.now());
        p1.set(d1, SetOptions.merge()).get();
        System.out.println("  proyectos/asistente-compras-ia actualizado.");

        // 2. erp-concesionaria
        DocumentReference p2 = db.collection("proyectos").document("erp-concesionaria");
        DocumentSnapshot s2 = p2.get().get();
        Timestamp timestampOriginal = null;
        if (s2.exists()) {
            if (s2.contains("actualizacionEn")) {
                timestampOriginal = s2.getTimestamp("actualizacionEn");
            } else if (s2.contains("actualizadoEn")) {
                timestampOriginal = s2.getTimestamp("actualizadoEn");
            }
        }
        if (timestampOriginal == null) {
            timestampOriginal = Timestamp.now();
        }

        Map<String, Object> d2 = new HashMap<>();
        d2.put("nombre", "Sistema ERP para Concesionaria");
        d2.put("descripcionCorta", "Backend con arquitectura en capas y API REST para la gestión del ciclo operativo de una concesionaria.");
        d2.put("problema", "Dispersión de información operativa (vehículos, prospectos, compras, ventas, caja y taller) en herramientas desconectadas.");
        d2.put("solucion", "Diseño de base de datos relacional normalizada con 32 tablas y API REST con arquitectura en capas (Controlador-Servicio-Repositorio) y frontend en React.");
        d2.put("categoria", "Backend / ERP");
        d2.put("estado", "MVP funcional / En desarrollo");
        d2.put("tecnologias", Arrays.asList(
                "Java", "Spring Boot", "Spring Data JPA", "Hibernate", "MySQL",
                "React", "JavaScript", "Axios", "React Router", "Vite"
        ));
        d2.put("funcionalidades", Arrays.asList(
                "Gestión de vehículos por VIN",
                "Módulo de compras y ventas",
                "Control de caja y movimientos",
                "Órdenes de taller",
                "Endpoints REST para entidades del dominio"
        ));
        d2.put("githubUrl", "https://github.com/sergiorc182/ERP-concesionaria-");
        d2.put("orden", 2L);
        d2.put("destacado", true);
        d2.put("visible", true);
        d2.put("actualizadoEn", timestampOriginal);
        // Eliminar clave errónea actualizacionEn
        d2.put("actualizacionEn", FieldValue.delete());
        p2.set(d2, SetOptions.merge()).get();
        System.out.println("  proyectos/erp-concesionaria actualizado (actualizacionEn renombrado a actualizadoEn).");

        // 3. sistema-kiosco
        DocumentReference p3 = db.collection("proyectos").document("sistema-kiosco");
        Map<String, Object> d3 = new HashMap<>();
        d3.put("nombre", "Sistema de Gestión para Kiosco");
        d3.put("descripcionCorta", "Sistema de escritorio para administración comercial: control de ventas, inventario, caja y proveedores.");
        d3.put("problema", "Falta de centralización operativa en el comercio diario, dificultando el control de stock, caja por turnos y cuentas con proveedores.");
        d3.put("solucion", "Aplicación de escritorio con arquitectura modular en POO y persistencia relacional para registro ágil de operaciones.");
        d3.put("categoria", "Desktop / Gestión");
        d3.put("estado", "Completado");
        d3.put("tecnologias", Arrays.asList("Python", "Tkinter", "MySQL", "POO"));
        d3.put("funcionalidades", Arrays.asList(
                "Control de caja y turnos",
                "Administración de stock e inventario",
                "Registro de ventas diarias",
                "Gestión de compras y proveedores",
                "Módulo de usuarios y roles"
        ));
        d3.put("githubUrl", "https://github.com/sergiorc182/Kiosco-CRM");
        d3.put("orden", 3L);
        d3.put("destacado", true);
        d3.put("visible", true);
        d3.put("actualizadoEn", Timestamp.now());
        p3.set(d3, SetOptions.merge()).get();
        System.out.println("  proyectos/sistema-kiosco actualizado.");

        // 4. clementina
        DocumentReference p4 = db.collection("proyectos").document("clementina");
        Map<String, Object> d4 = new HashMap<>();
        d4.put("nombre", "Clementina - Gestión Académica");
        d4.put("descripcionCorta", "Plataforma web para gestión de trámites académicos de alumnos y panel de preceptoría para el ISFT N.º 182.");
        d4.put("problema", "Base de datos heredada desnormalizada y procesos manuales para inscripción a finales y regularidades.");
        d4.put("solucion", "Rediseño y normalización de la base de datos en 3FN y desarrollo de plataforma web modular para trámites y preceptoría.");
        d4.put("categoria", "Web / Gestión");
        d4.put("estado", "Funcional en entorno local");
        d4.put("tecnologias", Arrays.asList("PHP", "PDO", "MySQL", "JavaScript", "HTML", "CSS"));
        d4.put("funcionalidades", Arrays.asList(
                "Inscripción a mesas de examen final",
                "Consulta de historial académico",
                "Matriculación a carreras",
                "Panel administrativo para preceptoría",
                "Emisión de comprobantes"
        ));
        d4.put("githubUrl", "https://github.com/sergiorc182/clementina");
        d4.put("orden", 4L);
        d4.put("destacado", false);
        d4.put("visible", true);
        d4.put("actualizadoEn", Timestamp.now());
        p4.set(d4, SetOptions.merge()).get();
        System.out.println("  proyectos/clementina actualizado.");

        // 5. encuesta-nutricional
        DocumentReference p5 = db.collection("proyectos").document("encuesta-nutricional");
        Map<String, Object> d5 = new HashMap<>();
        d5.put("nombre", "Sistema de Encuesta Nutricional");
        d5.put("descripcionCorta", "Prototipo web cliente-servidor con persistencia relacional para cuestionarios dinámicos y administración.");
        d5.put("problema", "Necesidad de servir preguntas y opciones de forma dinámica desde base de datos y permitir gestión administrativa.");
        d5.put("solucion", "Desarrollo de API y aplicación web cliente-servidor con Flask y MySQL, complementado con herramienta de administración.");
        d5.put("categoria", "Web / Prototipo");
        d5.put("estado", "Prototipo / En desarrollo");
        d5.put("tecnologias", Arrays.asList("Python", "Flask", "MySQL", "JavaScript", "HTML", "CSS"));
        d5.put("funcionalidades", Arrays.asList(
                "Carga dinámica de preguntas desde API",
                "Navegación secuencial de cuestionario",
                "Administración de preguntas y opciones",
                "Consultas con JOIN y agregación"
        ));
        d5.put("githubUrl", "");
        d5.put("orden", 5L);
        d5.put("destacado", false);
        d5.put("visible", true);
        d5.put("actualizadoEn", Timestamp.now());
        p5.set(d5, SetOptions.merge()).get();
        System.out.println("  proyectos/encuesta-nutricional actualizado.");
    }

    private static void actualizarConocimientos(Firestore db) throws Exception {
        actualizarDocConocimiento(db, "analisis-funcional",
                "Análisis Funcional",
                "Análisis de Sistemas",
                "Metodología",
                "Relevamiento y análisis de requerimientos, especificación de casos de uso, modelado de procesos y diagramado de clases y entidad-relación.",
                true, 1L);

        actualizarDocConocimiento(db, "bases-datos",
                "Bases de Datos",
                "Persistencia",
                "Bases de Datos",
                "Diseño relacional, normalización (1FN a 3FN), integridad referencial, transacciones y consultas con JOIN y agregación. Experiencia en MySQL y MariaDB.",
                true, 2L);

        actualizarDocConocimiento(db, "desarrollo-web",
                "Desarrollo Web",
                "Desarrollo",
                "Web",
                "Maquetación semántica con HTML5 y CSS3 responsive (Flexbox, Grid), JavaScript vanilla (DOM, Fetch API, Canvas) y backend web con PHP y Python (Flask).",
                true, 3L);

        actualizarDocConocimiento(db, "herramientas",
                "Herramientas",
                "Metodologías y Herramientas",
                "Herramientas",
                "Control de versiones con Git y GitHub, gestión de proyectos y compilación con Maven, pruebas de APIs con Postman y aplicación de metodologías ágiles (SCRUM).",
                false, 4L);

        actualizarDocConocimiento(db, "programacion-java",
                "Programación Java",
                "Lenguajes y Backend",
                "Backend",
                "Programación Orientada a Objetos (POO), herencia, interfaces, colecciones y persistencia relacional con JDBC y desarrollo inicial con Spring Boot.",
                true, 5L);
    }

    private static void actualizarDocConocimiento(Firestore db, String id, String nombre, String categoria,
                                                 String tipo, String descripcion, boolean destacado, long orden) throws Exception {
        DocumentReference docRef = db.collection("conocimientos").document(id);
        Map<String, Object> data = new HashMap<>();
        data.put("nombre", nombre);
        data.put("categoria", categoria);
        data.put("tipo", tipo);
        data.put("nivel", "");
        data.put("descripcion", descripcion);
        data.put("destacado", destacado);
        data.put("orden", orden);
        data.put("visible", true);

        docRef.set(data, SetOptions.merge()).get();
        System.out.println("  conocimientos/" + id + " actualizado.");
    }
}
