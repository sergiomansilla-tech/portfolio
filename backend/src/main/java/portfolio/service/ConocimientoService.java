package portfolio.service;

import portfolio.model.Conocimiento;
import portfolio.repository.ConocimientoRepository;
import portfolio.util.RepositoryException;

import java.util.Comparator;
import java.util.List;

public class ConocimientoService {

    private final ConocimientoRepository repository = new ConocimientoRepository();

    public List<Conocimiento> getConocimientos() throws RepositoryException {
        return repository.findAll().stream()
                .filter(conocimiento -> !Boolean.FALSE.equals(conocimiento.getVisible()))
                .sorted(Comparator.comparing(
                        Conocimiento::getOrden,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }
}
