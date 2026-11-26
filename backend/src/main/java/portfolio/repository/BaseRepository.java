package portfolio.repository;

import com.google.cloud.firestore.DocumentSnapshot;
import portfolio.model.Identifiable;
import portfolio.util.RepositoryException;

abstract class BaseRepository {

    protected <T extends Identifiable> T toModel(DocumentSnapshot snapshot, Class<T> type)
            throws RepositoryException {
        try {
            T model = snapshot.toObject(type);
            if (model != null) {
                model.setId(snapshot.getId());
            }
            return model;
        } catch (Exception exception) {
            throw new RepositoryException("No se pudo mapear el documento " + snapshot.getId(), exception);
        }
    }
}
