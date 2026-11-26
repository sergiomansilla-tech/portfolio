package portfolio.util;

import com.google.cloud.firestore.DocumentSnapshot;
import portfolio.config.FirebaseConfig;

public final class FirestoreConnectionCheck {

    private FirestoreConnectionCheck() {
    }

    public static void main(String[] args) {
        if (!FirebaseConfig.hasCredentialsConfigured()) {
            System.out.println("ERROR: GOOGLE_APPLICATION_CREDENTIALS no está configurada.");
            return;
        }

        try {
            DocumentSnapshot snapshot = FirebaseConfig.getFirestore()
                    .collection("perfil")
                    .document("principal")
                    .get()
                    .get();
            System.out.println("Firestore conectado. perfil/principal existe=" + snapshot.exists());
        } catch (FirestoreConnectionException e) {
            System.out.println("ERROR de conexión: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("ERROR inesperado: " + e.getClass().getSimpleName());
        }
    }
}
