package portfolio.repository;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import portfolio.config.FirebaseConfig;
import portfolio.util.RepositoryException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PreguntaFrecuenteRepository {

    public List<Map<String, Object>> findAll() throws RepositoryException {
        try {
            Firestore db = FirebaseConfig.getFirestore();
            List<Map<String, Object>> preguntas = new ArrayList<>();
            for (DocumentSnapshot snapshot : db.collection("preguntas_frecuentes").get().get().getDocuments()) {
                Map<String, Object> datos = snapshot.getData();
                if (datos != null && !datos.isEmpty()) {
                    preguntas.add(datos);
                }
            }
            return preguntas;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new RepositoryException("Lectura interrumpida de preguntas_frecuentes", exception);
        } catch (Exception exception) {
            throw new RepositoryException("No se pudo leer la colección preguntas_frecuentes", exception);
        }
    }
}
