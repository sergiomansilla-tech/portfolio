package portfolio.service;

import portfolio.model.Conocimiento;
import portfolio.repository.ConocimientoRepository;
import portfolio.util.RepositoryException;
import portfolio.util.TtlCache;

import java.util.Comparator;
import java.util.List;

public class ConocimientoService {

    private final ConocimientoRepository repository = new ConocimientoRepository();
    private final TtlCache<List<Conocimiento>> cache = new TtlCache<>();

    public List<Conocimiento> getConocimientos() throws RepositoryException {
        return cache.getOrLoad(() -> repository.findAll().stream()
                .filter(conocimiento -> !Boolean.FALSE.equals(conocimiento.getVisible()))
                .sorted(Comparator.comparing(
                        Conocimiento::getOrden,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList());
    }
}
