package portfolio.service;

import portfolio.model.Perfil;
import portfolio.repository.PerfilRepository;
import portfolio.util.RepositoryException;
import portfolio.util.ResourceNotFoundException;
import portfolio.util.TtlCache;

import java.util.Optional;

public class PerfilService {

    private final PerfilRepository repository = new PerfilRepository();
    private final TtlCache<Optional<Perfil>> cache = new TtlCache<>();

    public Perfil getPerfil() throws RepositoryException, ResourceNotFoundException {
        Optional<Perfil> perfil = cache.getOrLoad(repository::findPrincipal);
        if (perfil.isEmpty() || Boolean.FALSE.equals(perfil.get().getActivo())) {
            throw new ResourceNotFoundException("perfil/principal no disponible");
        }
        return perfil.get();
    }
}
