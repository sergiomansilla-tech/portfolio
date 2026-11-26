package portfolio.repository;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import portfolio.config.FirebaseConfig;
import portfolio.model.Experiencia;
import portfolio.util.RepositoryException;

import java.util.ArrayList;
import java.util.List;

public class ExperienciaRepository extends BaseRepository {

    public List<Experiencia> findAll() throws RepositoryException {
        try {
            Firestore db = FirebaseConfig.getFirestore();
            List<Experiencia> experiencias = new ArrayList<>();
            for (DocumentSnapshot snapshot : db.collection("experiencias").get().get().getDocuments()) {
                Experiencia experiencia = toModel(snapshot, Experiencia.class);
                if (experiencia != null) {
                    experiencias.add(experiencia);
                }
            }
            return experiencias;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new RepositoryException("Lectura interrumpida de experiencias", exception);
        } catch (Exception exception) {
            throw new RepositoryException("No se pudo leer la colección experiencias", exception);
        }
    }
}
