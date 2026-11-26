package portfolio.service;

import portfolio.model.Experiencia;
import portfolio.repository.ExperienciaRepository;
import portfolio.util.RepositoryException;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class ExperienciaService {

    public static final String ID_EXCLUIDO_LEGACY = "ceramica-sp";

    private final ExperienciaRepository repository = new ExperienciaRepository();

    public List<Experiencia> getExperiencias() throws RepositoryException {
        return filtrarYOrdenar(repository.findAll());
    }

    public static List<Experiencia> filtrarYOrdenar(List<Experiencia> experiencias) {
        if (experiencias == null) {
            return List.of();
        }
        return experiencias.stream()
                .filter(e -> e != null
                        && !Boolean.FALSE.equals(e.getVisible())
                        && !ID_EXCLUIDO_LEGACY.equalsIgnoreCase(e.getId()))
                .sorted(Comparator.comparing(Experiencia::getOrden,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
    }
}
