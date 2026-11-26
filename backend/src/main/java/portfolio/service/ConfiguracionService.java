package portfolio.service;

import portfolio.model.AgenteAjustes;
import portfolio.model.ConfiguracionAgente;
import portfolio.repository.ConfiguracionRepository;
import portfolio.util.RepositoryException;
import portfolio.util.ResourceNotFoundException;
import portfolio.util.TtlCache;

import java.util.Optional;

public class ConfiguracionService {

    private final ConfiguracionRepository repository = new ConfiguracionRepository();
    private final TtlCache<Optional<ConfiguracionAgente>> cachePublico = new TtlCache<>();
    private final TtlCache<AgenteAjustes> cacheAjustes = new TtlCache<>();

    public ConfiguracionAgente getAgente() throws RepositoryException, ResourceNotFoundException {
        return cachePublico.getOrLoad(() -> repository.findAgentePublico()
                        .map(datos -> new ConfiguracionAgente(true, datos)))
                .orElseThrow(() -> new ResourceNotFoundException("cofiguracion/agente_ia no existe"));
    }

    /** Ajustes internos (temperatura, limites, permisos). Valores por defecto si el documento no existe. */
    public AgenteAjustes getAjustes() throws RepositoryException {
        return cacheAjustes.getOrLoad(() -> repository.findAgenteInterno()
                .map(AgenteAjustes::desde)
                .orElseGet(AgenteAjustes::porDefecto));
    }
}
