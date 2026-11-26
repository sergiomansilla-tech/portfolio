package portfolio.repository;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import portfolio.config.FirebaseConfig;
import portfolio.model.Conocimiento;
import portfolio.util.RepositoryException;

import java.util.ArrayList;
import java.util.List;

public class ConocimientoRepository extends BaseRepository {

    public List<Conocimiento> findAll() throws RepositoryException {
        try {
            Firestore db = FirebaseConfig.getFirestore();
            List<Conocimiento> conocimientos = new ArrayList<>();
            for (DocumentSnapshot snapshot : db.collection("conocimientos").get().get().getDocuments()) {
                Conocimiento conocimiento = toModel(snapshot, Conocimiento.class);
                if (conocimiento != null) {
                    conocimientos.add(conocimiento);
                }
            }
            return conocimientos;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new RepositoryException("Lectura interrumpida de conocimientos", exception);
        } catch (Exception exception) {
            throw new RepositoryException("No se pudo leer la colección conocimientos", exception);
        }
    }
}
