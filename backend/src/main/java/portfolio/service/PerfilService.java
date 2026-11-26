package portfolio.service;

import portfolio.model.Perfil;
import portfolio.repository.PerfilRepository;
import portfolio.util.RepositoryException;
import portfolio.util.ResourceNotFoundException;

import java.util.Optional;

public class PerfilService {

    private final PerfilRepository repository = new PerfilRepository();

    public Perfil getPerfil() throws RepositoryException, ResourceNotFoundException {
        Optional<Perfil> perfil = repository.findPrincipal();
        if (perfil.isEmpty() || Boolean.FALSE.equals(perfil.get().getActivo())) {
            throw new ResourceNotFoundException("perfil/principal no disponible");
        }
        return perfil.get();
    }
}
