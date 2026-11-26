package portfolio.service;

import portfolio.repository.PreguntaFrecuenteRepository;
import portfolio.util.RepositoryException;

import java.util.List;
import java.util.Map;

public class PreguntaFrecuenteService {

    private final PreguntaFrecuenteRepository repository = new PreguntaFrecuenteRepository();

    public List<Map<String, Object>> getPreguntas() throws RepositoryException {
        return repository.findAll();
    }
}
