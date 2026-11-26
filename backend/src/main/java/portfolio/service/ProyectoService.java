package portfolio.service;

import portfolio.model.Proyecto;
import portfolio.repository.ProyectoRepository;
import portfolio.util.RepositoryException;
import portfolio.util.TtlCache;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class ProyectoService {

    public static final Set<String> IDS_MOVIDOS_A_EXPERIENCIA = Set.of(
            "clementina",
            "encuesta-nutricional"
    );

    private final ProyectoRepository repository = new ProyectoRepository();
    private final TtlCache<List<Proyecto>> cache = new TtlCache<>();

    public List<Proyecto> getProyectos() throws RepositoryException {
        return cache.getOrLoad(() -> filtrarYOrdenar(repository.findAll()));
    }

    public static List<Proyecto> filtrarYOrdenar(List<Proyecto> proyectos) {
        if (proyectos == null) {
            return List.of();
        }
        return proyectos.stream()
                .filter(proyecto -> proyecto != null
                        && !Boolean.FALSE.equals(proyecto.getVisible())
                        && !esMovidoAExperiencia(proyecto.getId()))
                .sorted(Comparator.comparing(
                        Proyecto::getOrden,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    private static boolean esMovidoAExperiencia(String id) {
        return id != null && IDS_MOVIDOS_A_EXPERIENCIA.contains(id.toLowerCase(Locale.ROOT));
    }
}
