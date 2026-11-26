package portfolio.service;

import com.google.cloud.Timestamp;
import portfolio.model.AgenteAjustes;
import portfolio.model.Conocimiento;
import portfolio.model.ContextoAgente;
import portfolio.model.Experiencia;
import portfolio.model.Formacion;
import portfolio.model.Perfil;
import portfolio.model.Proyecto;
import portfolio.util.RepositoryException;
import portfolio.util.ResourceNotFoundException;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Arma el contexto autorizado para el agente a partir de los documentos publicos
 * del portfolio (perfil, proyectos, experiencias, formacion, conocimientos).
 * No usa conocimiento_ia (documentos internos / visible=false) ni cofiguracion.
 */
public class KnowledgeService implements AgenteService.ContextoProvider {

    static final int MAX_CAMPO = 700;
    static final int MAX_CONTEXTO = 14000;
    private static final long CACHE_MILLIS = 5 * 60 * 1000L;
    private static final DateTimeFormatter MES = DateTimeFormatter.ofPattern("MM/yyyy")
            .withZone(ZoneId.of("America/Argentina/Buenos_Aires"));

    /** Caso legacy publicado como pagina estatica en proyectos.html / proyecto-farmacia.html. */
    private static final String FARMACIA_LEGACY = "Sistema de Gestion para Farmacia POS (caso legacy publicado en el sitio, pagina proyecto-farmacia.html): "
            + "sistema POS de escritorio con Java, Swing y MySQL (POO). Modulos de caja, historial de ventas, compras, proveedores, "
            + "clientes, usuarios y roles. Codigo: https://github.com/sergiomansilla-tech/Sistema-Farmacia-POS";

    private final PerfilService perfilService = new PerfilService();
    private final ProyectoService proyectoService = new ProyectoService();
    private final ExperienciaService experienciaService = new ExperienciaService();
    private final FormacionService formacionService = new FormacionService();
    private final ConocimientoService conocimientoService = new ConocimientoService();

    private Datos cache;
    private long cacheHasta;

    private static final class Datos {
        Perfil perfil;
        List<Proyecto> proyectos = List.of();
        List<Experiencia> experiencias = List.of();
        Formacion formacion;
        List<Conocimiento> conocimientos = List.of();
    }

    @Override
    public ContextoAgente obtener(AgenteAjustes ajustes) throws RepositoryException {
        Datos datos = cargar();
        return construir(datos.perfil, datos.proyectos, datos.experiencias, datos.formacion,
                datos.conocimientos, ajustes);
    }

    private synchronized Datos cargar() throws RepositoryException {
        long ahora = System.currentTimeMillis();
        if (cache != null && ahora < cacheHasta) {
            return cache;
        }
        Datos datos = new Datos();
        try {
            datos.perfil = perfilService.getPerfil();
        } catch (ResourceNotFoundException ignorado) {
            datos.perfil = null;
        }
        datos.proyectos = proyectoService.getProyectos();
        datos.experiencias = experienciaService.getExperiencias();
        try {
            datos.formacion = formacionService.getFormacion();
        } catch (ResourceNotFoundException ignorado) {
            datos.formacion = null;
        }
        datos.conocimientos = conocimientoService.getConocimientos();
        cache = datos;
        cacheHasta = ahora + CACHE_MILLIS;
        return datos;
    }

    /** Construccion pura (sin acceso a Firestore): facilita las pruebas. */
    public static ContextoAgente construir(Perfil perfil, List<Proyecto> proyectos, List<Experiencia> experiencias,
                                           Formacion formacion, List<Conocimiento> conocimientos,
                                           AgenteAjustes ajustes) {
        StringBuilder sb = new StringBuilder();
        List<String> fuentes = new ArrayList<>();

        if (ajustes.isPermitirPerfil()) {
            if (perfil != null && !Boolean.FALSE.equals(perfil.getActivo())) {
                sb.append("## PERFIL\n");
                linea(sb, "Nombre", join(perfil.getNombre(), perfil.getApellido()));
                linea(sb, "Titulo profesional", perfil.getTituloProfesional());
                linea(sb, "Especialidad", perfil.getEspecialidad());
                linea(sb, "Presentacion", perfil.getPresentacion());
                linea(sb, "Sobre mi", perfil.getSobreMi());
                linea(sb, "Objetivo profesional", perfil.getObjetivoProfesional());
                linea(sb, "Estado academico", perfil.getEstadoAcademico());
                linea(sb, "Disponibilidad", perfil.getDisponibilidad());
                linea(sb, "Ubicacion", perfil.getUbicacion());
                linea(sb, "Email de contacto", perfil.getEmail());
                linea(sb, "GitHub", perfil.getGithub());
                linea(sb, "LinkedIn", perfil.getLinkedin());
                sb.append('\n');
                fuentes.add("perfil");
            }
            if (formacion != null && !Boolean.FALSE.equals(formacion.getVisible())) {
                sb.append("## FORMACION\n");
                linea(sb, "Carrera", formacion.getNombre());
                linea(sb, "Institucion", formacion.getInstitucion());
                linea(sb, "Nivel", formacion.getNivel());
                linea(sb, "Estado", formacion.getEstado());
                linea(sb, "Descripcion", formacion.getDescripcion());
                linea(sb, "Inicio", mes(formacion.getFechaInicio()));
                linea(sb, "Temas", lista(formacion.getConocimientos()));
                sb.append('\n');
                fuentes.add("formacion");
            }
            List<Experiencia> experienciasVisibles = ExperienciaService.filtrarYOrdenar(experiencias);
            if (!experienciasVisibles.isEmpty()) {
                sb.append("## EXPERIENCIA EN DESARROLLO DE SOFTWARE\n");
                for (Experiencia experiencia : experienciasVisibles) {
                    String encabezado = join(experiencia.getPuesto(),
                            hay(experiencia.getEmpresa()) ? "- " + experiencia.getEmpresa() : "");
                    if (hay(encabezado)) {
                        sb.append("### ").append(limpiar(encabezado)).append('\n');
                    }
                    linea(sb, "Proyecto / Institucion", experiencia.getEmpresa());
                    linea(sb, "Rol", experiencia.getPuesto());
                    linea(sb, "Tipo", experiencia.getTipo());
                    linea(sb, "Modalidad", experiencia.getModalidad());
                    linea(sb, "Estado", experiencia.getActualmente());
                    linea(sb, "Descripcion", experiencia.getDescripcion());
                    linea(sb, "Desde", mes(experiencia.getFechaInicio()));
                    linea(sb, "Hasta", mes(experiencia.getFechaFin()));
                    linea(sb, "Responsabilidades", lista(experiencia.getResponsabilidades()));
                    linea(sb, "Logros", lista(experiencia.getLogros()));
                    linea(sb, "Tecnologias", lista(experiencia.getTecnologias()));
                    linea(sb, "URL publicada", experiencia.getUrl());
                    sb.append('\n');
                }
                fuentes.add("experiencias");
            }
        }

        if (ajustes.isPermitirTecnicas() && conocimientos != null) {
            List<Conocimiento> visibles = conocimientos.stream()
                    .filter(c -> c != null && !Boolean.FALSE.equals(c.getVisible()))
                    .collect(Collectors.toList());
            if (!visibles.isEmpty()) {
                sb.append("## CONOCIMIENTOS\n");
                for (Conocimiento c : visibles) {
                    sb.append("- ").append(limpiar(c.getNombre()));
                    if (hay(c.getCategoria())) {
                        sb.append(" [").append(limpiar(c.getCategoria())).append(']');
                    }
                    if (hay(c.getNivel())) {
                        sb.append(" (nivel: ").append(limpiar(c.getNivel())).append(')');
                    }
                    if (hay(c.getDescripcion())) {
                        sb.append(": ").append(limpiar(c.getDescripcion()));
                    }
                    sb.append('\n');
                }
                sb.append("Nota: Spring Boot es conocimiento inicial, no avanzado.\n\n");
                fuentes.add("conocimientos");
            }
        }

        if (ajustes.isPermitirProyectos() && proyectos != null) {
            List<Proyecto> visibles = proyectos.stream()
                    .filter(p -> p != null && !Boolean.FALSE.equals(p.getVisible()) && hay(p.getNombre()))
                    .collect(Collectors.toList());
            if (!visibles.isEmpty()) {
                sb.append("## PROYECTOS\n");
                for (Proyecto p : visibles) {
                    sb.append("### ").append(limpiar(p.getNombre())).append('\n');
                    linea(sb, "Categoria", p.getCategoria());
                    linea(sb, "Estado", p.getEstado());
                    linea(sb, "Resumen", p.getDescripcionCorta());
                    linea(sb, "Descripcion", p.getDescripcion());
                    linea(sb, "Problema", p.getProblema());
                    linea(sb, "Solucion", p.getSolucion());
                    linea(sb, "Tecnologias", lista(p.getTecnologias()));
                    linea(sb, "Funcionalidades", lista(p.getFuncionalidades()));
                    linea(sb, "Repositorio", p.getGithubUrl());
                    linea(sb, "Demo", p.getDemoUrl());
                    if ("sistema-kiosco".equals(p.getId())) {
                        linea(sb, "Pagina de detalle en el sitio", "proyecto-kiosco.html");
                    }
                    sb.append('\n');
                }
                sb.append("### ").append(FARMACIA_LEGACY).append("\n\n");
                fuentes.add("proyectos");
            }
        }

        String texto = sb.toString();
        if (texto.length() > MAX_CONTEXTO) {
            texto = texto.substring(0, MAX_CONTEXTO);
        }
        return new ContextoAgente(texto, fuentes);
    }

    private static void linea(StringBuilder sb, String etiqueta, String valor) {
        if (hay(valor)) {
            sb.append(etiqueta).append(": ").append(limpiar(valor)).append('\n');
        }
    }

    private static boolean hay(String valor) {
        return valor != null && !valor.isBlank();
    }

    private static String join(String a, String b) {
        return ((a == null ? "" : a.trim()) + " " + (b == null ? "" : b.trim())).trim();
    }

    private static String lista(List<String> valores) {
        if (valores == null) {
            return "";
        }
        return valores.stream().filter(KnowledgeService::hay)
                .map(KnowledgeService::limpiar).collect(Collectors.joining(", "));
    }

    private static String mes(Timestamp timestamp) {
        return timestamp == null ? "" : MES.format(Instant.ofEpochSecond(timestamp.getSeconds()));
    }

    /** Quita caracteres de control, colapsa espacios y acota la longitud del campo. */
    static String limpiar(String valor) {
        if (valor == null) {
            return "";
        }
        String limpio = valor.replaceAll("[\\p{Cntrl}&&[^\\n]]", " ").replaceAll("\\s+", " ").trim();
        return limpio.length() > MAX_CAMPO ? limpio.substring(0, MAX_CAMPO) : limpio;
    }
}
