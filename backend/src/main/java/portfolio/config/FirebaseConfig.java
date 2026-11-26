package portfolio.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.FirestoreOptions;
import portfolio.util.FirestoreConnectionException;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

public final class FirebaseConfig {

    private static final String CREDENTIALS_ENV = "GOOGLE_APPLICATION_CREDENTIALS";
    private static final String PROJECT_ID_ENV = "FIREBASE_PROJECT_ID";
    private static final String DEFAULT_PROJECT_ID = "portfolio-c61bb";

    private static volatile Firestore firestore;

    private FirebaseConfig() {
    }

    public static synchronized Firestore getFirestore() throws FirestoreConnectionException {
        if (firestore != null) {
            return firestore;
        }
        try {
            FirestoreOptions options = FirestoreOptions.newBuilder()
                    .setCredentials(loadCredentials())
                    .setProjectId(getProjectId())
                    .build();
            firestore = options.getService();
            return firestore;
        } catch (FirestoreConnectionException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw new FirestoreConnectionException(
                    "No se pudo inicializar Firestore (" + exception.getClass().getSimpleName() + ")");
        }
    }

    public static synchronized void closeFirestore() {
        if (firestore != null) {
            try {
                firestore.close();
            } catch (Exception ignored) {
            }
            firestore = null;
        }
    }

    public static boolean hasCredentialsConfigured() {
        String path = System.getenv(CREDENTIALS_ENV);
        return path != null && !path.isBlank();
    }

    public static String getProjectId() {
        String configured = System.getenv(PROJECT_ID_ENV);
        if (configured == null || configured.isBlank()) {
            return DEFAULT_PROJECT_ID;
        }
        return configured;
    }

    private static GoogleCredentials loadCredentials() throws FirestoreConnectionException {
        String path = System.getenv(CREDENTIALS_ENV);
        if (path == null || path.isBlank()) {
            throw new FirestoreConnectionException(
                    "Falta la variable GOOGLE_APPLICATION_CREDENTIALS");
        }
        try (InputStream in = new FileInputStream(path)) {
            return GoogleCredentials.fromStream(in);
        } catch (IOException exception) {
            throw new FirestoreConnectionException(
                    "No se pudieron leer las credenciales de Firestore");
        }
    }
}
