package portfolio.repository;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import portfolio.config.FirebaseConfig;
import portfolio.model.Formacion;
import portfolio.util.RepositoryException;

import java.util.Optional;

public class FormacionRepository extends BaseRepository {

    public Optional<Formacion> findAnalisisDeSistemas() throws RepositoryException {
        try {
            Firestore db = FirebaseConfig.getFirestore();
            DocumentSnapshot snapshot = db.collection("formacion")
                    .document("analisis-de-sistemas").get().get();
            if (!snapshot.exists()) {
                return Optional.empty();
            }
            return Optional.ofNullable(toModel(snapshot, Formacion.class));
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new RepositoryException("Lectura interrumpida de formacion/analisis-de-sistemas", exception);
        } catch (Exception exception) {
            throw new RepositoryException("No se pudo leer formacion/analisis-de-sistemas", exception);
        }
    }
}
