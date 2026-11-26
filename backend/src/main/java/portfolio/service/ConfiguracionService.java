package portfolio.service;

import portfolio.model.AgenteAjustes;
import portfolio.model.ConfiguracionAgente;
import portfolio.repository.ConfiguracionRepository;
import portfolio.util.RepositoryException;
import portfolio.util.ResourceNotFoundException;

public class ConfiguracionService {

    private final ConfiguracionRepository repository = new ConfiguracionRepository();

    public ConfiguracionAgente getAgente() throws RepositoryException, ResourceNotFoundException {
        return repository.findAgentePublico()
                .map(datos -> new ConfiguracionAgente(true, datos))
                .orElseThrow(() -> new ResourceNotFoundException("cofiguracion/agente_ia no existe"));
    }

    /** Ajustes internos (temperatura, limites, permisos). Valores por defecto si el documento no existe. */
    public AgenteAjustes getAjustes() throws RepositoryException {
        return repository.findAgenteInterno().map(AgenteAjustes::desde).orElseGet(AgenteAjustes::porDefecto);
    }
}
