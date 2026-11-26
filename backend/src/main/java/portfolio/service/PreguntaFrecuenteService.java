package portfolio.service;

import portfolio.repository.PreguntaFrecuenteRepository;
import portfolio.util.RepositoryException;
import portfolio.util.TtlCache;

import java.util.List;
import java.util.Map;

public class PreguntaFrecuenteService {

    private final PreguntaFrecuenteRepository repository = new PreguntaFrecuenteRepository();
    private final TtlCache<List<Map<String, Object>>> cache = new TtlCache<>();

    public List<Map<String, Object>> getPreguntas() throws RepositoryException {
        return cache.getOrLoad(repository::findAll);
    }
}
