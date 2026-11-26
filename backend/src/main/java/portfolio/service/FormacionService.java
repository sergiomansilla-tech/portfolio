package portfolio.service;

import portfolio.model.Formacion;
import portfolio.repository.FormacionRepository;
import portfolio.util.RepositoryException;
import portfolio.util.ResourceNotFoundException;
import portfolio.util.TtlCache;

import java.util.Optional;

public class FormacionService {

    private final FormacionRepository repository = new FormacionRepository();
    private final TtlCache<Optional<Formacion>> cache = new TtlCache<>();

    public Formacion getFormacion() throws RepositoryException, ResourceNotFoundException {
        Optional<Formacion> formacion = cache.getOrLoad(repository::findAnalisisDeSistemas);
        if (formacion.isEmpty() || Boolean.FALSE.equals(formacion.get().getVisible())) {
            throw new ResourceNotFoundException("formacion/analisis-de-sistemas no disponible");
        }
        return formacion.get();
    }
}
