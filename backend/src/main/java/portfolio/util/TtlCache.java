package portfolio.util;

import java.util.function.LongSupplier;

/**
 * Cache en memoria con TTL fijo y carga sincronizada (single-flight) para evitar
 * consultas duplicadas simultaneas contra Firestore. Nunca almacena errores ni
 * respuestas del chatbot.
 */
public class TtlCache<T> {

    public static final long TTL_CINCO_MINUTOS_MS = 5 * 60 * 1000L;

    @FunctionalInterface
    public interface CheckedSupplier<T, E extends Exception> {
        T get() throws E;
    }

    private final long ttlMillis;
    private final LongSupplier reloj;
    private volatile Entry<T> entry;

    private static final class Entry<T> {
        final T value;
        final long expiresAt;

        Entry(T value, long expiresAt) {
            this.value = value;
            this.expiresAt = expiresAt;
        }
    }

    public TtlCache() {
        this(TTL_CINCO_MINUTOS_MS, System::currentTimeMillis);
    }

    public TtlCache(long ttlMillis, LongSupplier reloj) {
        if (ttlMillis < 1) {
            throw new IllegalArgumentException("TTL invalido");
        }
        this.ttlMillis = ttlMillis;
        this.reloj = reloj;
    }

    public <E extends Exception> T getOrLoad(CheckedSupplier<T, E> loader) throws E {
        long ahora = reloj.getAsLong();
        Entry<T> current = entry;
        if (current != null && ahora < current.expiresAt) {
            return current.value;
        }
        synchronized (this) {
            ahora = reloj.getAsLong();
            current = entry;
            if (current != null && ahora < current.expiresAt) {
                return current.value;
            }
            T loaded = loader.get();
            entry = new Entry<>(loaded, reloj.getAsLong() + ttlMillis);
            return loaded;
        }
    }

    public synchronized void invalidate() {
        entry = null;
    }
}
