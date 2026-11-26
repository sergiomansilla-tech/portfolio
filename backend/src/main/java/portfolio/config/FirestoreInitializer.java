package portfolio.config;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import portfolio.util.FirestoreConnectionException;

import java.util.logging.Logger;

@WebListener
public class FirestoreInitializer implements ServletContextListener {

    private static final Logger LOG = Logger.getLogger(FirestoreInitializer.class.getName());

    @Override
    public void contextInitialized(ServletContextEvent event) {
        try {
            FirebaseConfig.getFirestore();
            LOG.info("Firestore inicializado en el arranque");
        } catch (FirestoreConnectionException exception) {
            LOG.severe("No se pudo inicializar Firestore en el arranque");
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        FirebaseConfig.closeFirestore();
        LOG.info("Recursos de Firestore liberados al detener el contexto");
    }
}
