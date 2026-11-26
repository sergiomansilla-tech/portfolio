package portfolio.repository;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import portfolio.config.FirebaseConfig;
import portfolio.model.Proyecto;
import portfolio.util.RepositoryException;

import java.util.ArrayList;
import java.util.List;

public class ProyectoRepository extends BaseRepository {

    public List<Proyecto> findAll() throws RepositoryException {
        try {
            Firestore db = FirebaseConfig.getFirestore();
            List<Proyecto> proyectos = new ArrayList<>();
            for (DocumentSnapshot snapshot : db.collection("proyectos").get().get().getDocuments()) {
                Proyecto proyecto = toModel(snapshot, Proyecto.class);
                if (proyecto != null) {
                    proyectos.add(proyecto);
                }
            }
            return proyectos;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new RepositoryException("Lectura interrumpida de proyectos", exception);
        } catch (Exception exception) {
            throw new RepositoryException("No se pudo leer la colección proyectos", exception);
        }
    }
}
