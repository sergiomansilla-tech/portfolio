package portfolio.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.FirestoreOptions;
import portfolio.util.FirestoreConnectionException;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.function.Function;
import java.util.logging.Logger;

/**
 * Inicializacion segura de Cloud Firestore.
 * - En Google Cloud Run (o sin GOOGLE_APPLICATION_CREDENTIALS): utiliza Application Default
 *   Credentials (ADC) provistas por la cuenta de servicio asignada al servicio Cloud Run.
 * - En desarrollo local: permite indicar la ruta al JSON mediante GOOGLE_APPLICATION_CREDENTIALS
 *   (siempre fuera del repositorio y nunca dentro de la imagen Docker).
 */
public final class FirebaseConfig {

    private static final Logger LOG = Logger.getLogger(FirebaseConfig.class.getName());
    private static final String CREDENTIALS_ENV = "GOOGLE_APPLICATION_CREDENTIALS";
    private static final String PROJECT_ID_ENV = "FIREBASE_PROJECT_ID";
    private static final String GCP_PROJECT_ENV = "GOOGLE_CLOUD_PROJECT";
    private static final String CLOUD_RUN_SERVICE_ENV = "K_SERVICE";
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
        return !usesApplicationDefaultCredentials(System::getenv) || isCloudRunEnvironment(System::getenv);
    }

    public static boolean isCloudRunEnvironment() {
        return isCloudRunEnvironment(System::getenv);
    }

    static boolean isCloudRunEnvironment(Function<String, String> env) {
        String service = env.apply(CLOUD_RUN_SERVICE_ENV);
        return service != null && !service.isBlank();
    }

    static boolean usesApplicationDefaultCredentials(Function<String, String> env) {
        String path = env.apply(CREDENTIALS_ENV);
        return path == null || path.isBlank();
    }

    public static String getProjectId() {
        return resolveProjectId(System::getenv);
    }

    static String resolveProjectId(Function<String, String> env) {
        String configured = env.apply(PROJECT_ID_ENV);
        if (configured != null && !configured.isBlank()) {
            return configured.trim();
        }
        String gcpProject = env.apply(GCP_PROJECT_ENV);
        if (gcpProject != null && !gcpProject.isBlank()) {
            return gcpProject.trim();
        }
        return DEFAULT_PROJECT_ID;
    }

    private static GoogleCredentials loadCredentials() throws FirestoreConnectionException {
        String path = System.getenv(CREDENTIALS_ENV);
        if (path != null && !path.isBlank()) {
            LOG.info("Inicializando Firestore con credencial local configurada por entorno.");
            try (InputStream in = new FileInputStream(path.trim())) {
                return GoogleCredentials.fromStream(in);
            } catch (IOException exception) {
                throw new FirestoreConnectionException(
                        "No se pudieron leer las credenciales de Firestore");
            }
        }
        LOG.info("Inicializando Firestore mediante Application Default Credentials (ADC).");
        try {
            return GoogleCredentials.getApplicationDefault();
        } catch (IOException exception) {
            throw new FirestoreConnectionException(
                    "No se pudieron obtener Application Default Credentials para Firestore");
        }
    }
}
