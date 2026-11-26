package portfolio.util;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import portfolio.config.FirebaseConfig;

import java.util.Map;

public final class FirestoreSchemaInspector {

    private FirestoreSchemaInspector() {
    }

    public static void main(String[] args) throws Exception {
        Firestore db = FirebaseConfig.getFirestore();

        inspectDocument(db, "perfil", "principal", false);
        inspectCollection(db, "proyectos", false);
        inspectDocument(db, "experiencias", "ceramica-sp", false);
        inspectDocument(db, "formacion", "analisis-de-sistemas", false);
        inspectCollection(db, "conocimientos", false);
        inspectCollection(db, "preguntas_frecuentes", false);
        inspectDocument(db, "conocimiento_ia", "arquitectura-asistente-ia", false);
        inspectDocument(db, "cofiguracion", "agente_ia", true);
    }

    private static void inspectDocument(Firestore db, String collection, String id, boolean mask)
            throws Exception {
        DocumentSnapshot snapshot = db.collection(collection).document(id).get().get();
        System.out.println("--- " + collection + "/" + id + " existe=" + snapshot.exists());
        if (snapshot.exists()) {
            printFields(snapshot.getData(), mask);
        }
    }

    private static void inspectCollection(Firestore db, String collection, boolean mask)
            throws Exception {
        for (QueryDocumentSnapshot snapshot : db.collection(collection).get().get().getDocuments()) {
            System.out.println("--- " + collection + "/" + snapshot.getId());
            printFields(snapshot.getData(), mask);
        }
    }

    private static void printFields(Map<String, Object> data, boolean mask) {
        if (data == null || data.isEmpty()) {
            System.out.println("  (sin campos)");
            return;
        }
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            String type = value == null ? "null" : value.getClass().getSimpleName();
            String shown;
            if (value == null) {
                shown = "null";
            } else if (mask || isSensitive(key)) {
                shown = "***";
            } else if (value instanceof String) {
                String text = (String) value;
                shown = text.length() > 300 ? text.substring(0, 300) + "..." : text;
            } else {
                shown = value.toString();
            }
            System.out.println("  " + key + " : " + type + " = " + shown);
        }
    }

    private static boolean isSensitive(String key) {
        String normalized = key.toLowerCase();
        return normalized.contains("key")
                || normalized.contains("token")
                || normalized.contains("secret")
                || normalized.contains("password")
                || normalized.contains("credential")
                || normalized.contains("private");
    }
}
