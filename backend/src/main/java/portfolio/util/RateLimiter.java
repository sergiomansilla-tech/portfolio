package portfolio.util;

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.LongSupplier;

/**
 * Limitador de frecuencia en memoria por instancia (ventana deslizante por clave)
 * con techo estricto de claves para evitar crecimiento ilimitado de memoria.
 *
 * IMPORTANTE (Cloud Run): este limitador es local por instancia de contenedor y se
 * reinicia en cold starts. No sustituye un limite global distribuido; debe complementarse
 * con --max-instances en Cloud Run y cuotas/alertas de presupuesto en Google Cloud.
 * Implementa {@link RateLimitPolicy} para permitir sustituirlo en el futuro por una
 * implementacion distribuida sin alterar AgenteService.
 */
public class RateLimiter implements RateLimitPolicy {

    public static final int MAX_CLAVES_DEFECTO = 5000;

    private final int maxSolicitudes;
    private final long ventanaMillis;
    private final int maxClaves;
    private final LongSupplier reloj;
    private final Map<String, long[]> registros = new ConcurrentHashMap<>();

    public RateLimiter(int maxSolicitudes, long ventanaMillis) {
        this(maxSolicitudes, ventanaMillis, MAX_CLAVES_DEFECTO, System::currentTimeMillis);
    }

    public RateLimiter(int maxSolicitudes, long ventanaMillis, LongSupplier reloj) {
        this(maxSolicitudes, ventanaMillis, MAX_CLAVES_DEFECTO, reloj);
    }

    public RateLimiter(int maxSolicitudes, long ventanaMillis, int maxClaves, LongSupplier reloj) {
        if (maxSolicitudes < 1 || ventanaMillis < 1 || maxClaves < 1) {
            throw new IllegalArgumentException("Parametros de limite invalidos");
        }
        this.maxSolicitudes = maxSolicitudes;
        this.ventanaMillis = ventanaMillis;
        this.maxClaves = maxClaves;
        this.reloj = reloj;
    }

    /** @return true si la solicitud esta permitida y queda registrada. */
    @Override
    public boolean tryAcquire(String clave) {
        String key = clave == null || clave.isBlank() ? "desconocido" : clave;
        long ahora = reloj.getAsLong();

        if (!registros.containsKey(key) && registros.size() >= maxClaves) {
            limpiar(ahora);
            if (registros.size() >= maxClaves) {
                return false;
            }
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

    /** Cantidad actual de claves rastreadas en memoria (util para pruebas). */
    public int size() {
        return registros.size();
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
