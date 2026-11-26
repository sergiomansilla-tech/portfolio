package portfolio.repository;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import portfolio.config.FirebaseConfig;
import portfolio.model.Perfil;
import portfolio.util.RepositoryException;

import java.util.Optional;

public class PerfilRepository extends BaseRepository {

    public Optional<Perfil> findPrincipal() throws RepositoryException {
        try {
            Firestore db = FirebaseConfig.getFirestore();
            DocumentSnapshot snapshot = db.collection("perfil").document("principal").get().get();
            if (!snapshot.exists()) {
                return Optional.empty();
            }
            return Optional.ofNullable(toModel(snapshot, Perfil.class));
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new RepositoryException("Lectura interrumpida de perfil/principal", exception);
        } catch (Exception exception) {
            throw new RepositoryException("No se pudo leer perfil/principal", exception);
        }
    }
}
