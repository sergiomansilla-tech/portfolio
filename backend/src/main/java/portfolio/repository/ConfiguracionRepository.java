package portfolio.repository;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import portfolio.config.FirebaseConfig;
import portfolio.util.RepositoryException;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class ConfiguracionRepository {

    /**
     * Nombre real de la coleccion en Firestore. Contiene una errata historica
     * ("cofiguracion", sin la segunda n). No se renombra ni se duplica sin autorizacion.
     */
    static final String COLECCION = "cofiguracion";
    static final String DOCUMENTO = "agente_ia";

    private static final Set<String> CLAVES_PUBLICAS = Set.of(
            "nombre", "subtitulo", "mensajeBienvenida", "descripcion", "version", "activo", "idioma");

    /** Documento completo. Uso interno del backend; no debe enviarse al navegador. */
    public Optional<Map<String, Object>> findAgenteInterno() throws RepositoryException {
        try {
            Firestore db = FirebaseConfig.getFirestore();
            DocumentSnapshot snapshot = db.collection(COLECCION).document(DOCUMENTO).get().get();
            if (!snapshot.exists()) {
                return Optional.empty();
            }
            Map<String, Object> datos = snapshot.getData();
            return Optional.of(datos == null ? new LinkedHashMap<>() : datos);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new RepositoryException("Lectura interrumpida de " + COLECCION + "/" + DOCUMENTO, exception);
        } catch (Exception exception) {
            throw new RepositoryException("No se pudo leer " + COLECCION + "/" + DOCUMENTO, exception);
        }
    }

    /** Solo las claves publicas, filtradas. Los campos vacios no se incluyen. */
    public Optional<Map<String, Object>> findAgentePublico() throws RepositoryException {
        return findAgenteInterno().map(datos -> {
            Map<String, Object> publico = new LinkedHashMap<>();
            for (String clave : CLAVES_PUBLICAS) {
                Object valor = datos.get(clave);
                boolean vacio = valor == null || (valor instanceof String && ((String) valor).isBlank());
                if (!vacio) {
                    publico.put(clave, valor);
                }
            }
            return publico;
        });
    }
}
