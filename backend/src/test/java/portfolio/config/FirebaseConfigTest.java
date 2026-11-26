package portfolio.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FirebaseConfigTest {

    @Test
    @DisplayName("getProjectId debe devolver DEFAULT_PROJECT_ID si no hay variables de proyecto")
    void testProjectIdFallback() {
        assertEquals("portfolio-c61bb", FirebaseConfig.resolveProjectId(k -> null));
        assertEquals("gcp-proj", FirebaseConfig.resolveProjectId(
                k -> "GOOGLE_CLOUD_PROJECT".equals(k) ? "gcp-proj" : null));
        assertEquals("fb-proj", FirebaseConfig.resolveProjectId(
                k -> "FIREBASE_PROJECT_ID".equals(k) ? "fb-proj"
                        : ("GOOGLE_CLOUD_PROJECT".equals(k) ? "gcp-proj" : null)));
    }

    @Test
    @DisplayName("En Cloud Run sin GOOGLE_APPLICATION_CREDENTIALS debe usar Application Default Credentials (ADC)")
    void testUsesApplicationDefaultCredentialsInCloudRun() {
        assertTrue(FirebaseConfig.usesApplicationDefaultCredentials(k -> "K_SERVICE".equals(k) ? "portfolio" : null));
        assertTrue(FirebaseConfig.isCloudRunEnvironment(k -> "K_SERVICE".equals(k) ? "portfolio" : null));
        assertFalse(FirebaseConfig.usesApplicationDefaultCredentials(
                k -> "GOOGLE_APPLICATION_CREDENTIALS".equals(k) ? "/tmp/fake.json" : null));
        assertFalse(FirebaseConfig.isCloudRunEnvironment(k -> null));
    }

    @Test
    @DisplayName("closeFirestore no debe lanzar excepciones si la instancia no ha sido inicializada")
    void testCloseFirestoreSafeWhenNull() {
        assertDoesNotThrow(FirebaseConfig::closeFirestore);
    }
}
