package portfolio.util;

/**
 * Contrato de limitacion de frecuencia. Permite mantener hoy un limitador
 * en memoria por instancia ({@link RateLimiter}) y sustituirlo en el futuro
 * por un limitador global distribuido sin modificar los servicios consumidores.
 */
@FunctionalInterface
public interface RateLimitPolicy {

    boolean tryAcquire(String clave);
}
