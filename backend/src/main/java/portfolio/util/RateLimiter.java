package portfolio.util;

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.LongSupplier;

/**
 * Limitador de frecuencia en memoria (ventana deslizante por clave).
 * No persiste nada: se reinicia al reiniciar la aplicacion.
 */
public class RateLimiter {

    private static final int MAX_CLAVES = 5000;

    private final int maxSolicitudes;
    private final long ventanaMillis;
    private final LongSupplier reloj;
    private final Map<String, long[]> registros = new ConcurrentHashMap<>();

    public RateLimiter(int maxSolicitudes, long ventanaMillis) {
        this(maxSolicitudes, ventanaMillis, System::currentTimeMillis);
    }

    public RateLimiter(int maxSolicitudes, long ventanaMillis, LongSupplier reloj) {
        if (maxSolicitudes < 1 || ventanaMillis < 1) {
            throw new IllegalArgumentException("Parametros de limite invalidos");
        }
        this.maxSolicitudes = maxSolicitudes;
        this.ventanaMillis = ventanaMillis;
        this.reloj = reloj;
    }

    /** @return true si la solicitud esta permitida y queda registrada. */
    public boolean tryAcquire(String clave) {
        String key = clave == null || clave.isBlank() ? "desconocido" : clave;
        long ahora = reloj.getAsLong();
        if (registros.size() > MAX_CLAVES) {
            limpiar(ahora);
        }
        boolean[] permitido = {false};
        registros.compute(key, (k, actual) -> {
            long[] marcas = actual == null ? new long[maxSolicitudes] : actual;
            int libres = 0;
            int indiceLibre = -1;
            for (int i = 0; i < marcas.length; i++) {
                boolean vencida = marcas[i] == 0 || ahora - marcas[i] >= ventanaMillis;
                if (vencida) {
                    marcas[i] = 0;
                    libres++;
                    if (indiceLibre < 0) {
                        indiceLibre = i;
                    }
                }
            }
            if (libres > 0) {
                marcas[indiceLibre] = ahora;
                permitido[0] = true;
            }
            return marcas;
        });
        return permitido[0];
    }

    private void limpiar(long ahora) {
        Iterator<Map.Entry<String, long[]>> it = registros.entrySet().iterator();
        while (it.hasNext()) {
            long[] marcas = it.next().getValue();
            boolean activa = false;
            for (long marca : marcas) {
                if (marca != 0 && ahora - marca < ventanaMillis) {
                    activa = true;
                    break;
                }
            }
            if (!activa) {
                it.remove();
            }
        }
    }
}
