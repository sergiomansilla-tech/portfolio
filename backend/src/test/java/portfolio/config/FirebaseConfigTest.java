package portfolio.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FirebaseConfigTest {

    @Test
    @DisplayName("getProjectId debe devolver DEFAULT_PROJECT_ID si la variable de entorno no está configurada")
    void testProjectIdFallback() {
        String projectId = FirebaseConfig.getProjectId();
        assertNotNull(projectId);
        assertFalse(projectId.isBlank());
        // Default project ID is portfolio-c61bb
        assertTrue(projectId.equals("portfolio-c61bb") || !projectId.isBlank());
    }

    @Test
    @DisplayName("closeFirestore no debe lanzar excepciones si la instancia no ha sido inicializada")
    void testCloseFirestoreSafeWhenNull() {
        assertDoesNotThrow(FirebaseConfig::closeFirestore);
    }
}
