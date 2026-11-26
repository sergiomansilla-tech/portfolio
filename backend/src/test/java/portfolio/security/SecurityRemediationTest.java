package portfolio.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import portfolio.config.AgenteConfig;
import portfolio.config.SecurityHeadersFilter;
import portfolio.model.AgenteAjustes;
import portfolio.model.ContextoAgente;
import portfolio.service.AgenteService;
import portfolio.util.ChatException;
import portfolio.util.RateLimiter;
import portfolio.util.RepositoryException;
import portfolio.util.TtlCache;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

class SecurityRemediationTest {

    // ---- SEC-001: RateLimiter con techo de memoria y limite global por instancia ----

    @Test
    @DisplayName("SEC-001: RateLimiter limita la cantidad de claves en memoria y limpia vencidas")
    void rateLimiterRespetaTechoDeClavesYReutilizaTrasExpiracion() {
        AtomicLong reloj = new AtomicLong(1000);
        RateLimiter rl = new RateLimiter(2, 1000, 3, reloj::get);

        assertTrue(rl.tryAcquire("ip-1"));
        assertTrue(rl.tryAcquire("ip-2"));
        assertTrue(rl.tryAcquire("ip-3"));
        assertEquals(3, rl.size());

        // Saturado con claves activas: no crece por encima de maxClaves
        assertFalse(rl.tryAcquire("ip-4"));
        assertEquals(3, rl.size());

        // Al vencer la ventana, limpia claves vencidas y admite nuevas IPs
        reloj.addAndGet(1001);
        assertTrue(rl.tryAcquire("ip-4"));
        assertEquals(1, rl.size());
    }

    @Test
    @DisplayName("SEC-001: AgenteService aplica limite global por instancia ademas del limite por IP")
    void agenteServiceAplicaLimiteGlobalPorInstancia() throws Exception {
        AgenteConfig cfg = new AgenteConfig("clave-test", "modelo", null, 5, 5);
        AgenteService service = new AgenteService(
                cfg,
                (m, t, x) -> "ok",
                AgenteAjustes::porDefecto,
                a -> new ContextoAgente("## PERFIL\nNombre: Sergio\n", List.of("perfil")),
                new RateLimiter(10, 60_000),
                new RateLimiter(2, 60_000, 1, System::currentTimeMillis)
        );

        service.chatear("application/json", "{\"mensaje\":\"hola\"}", "ip-a");
        service.chatear("application/json", "{\"mensaje\":\"hola\"}", "ip-b");

        ChatException ex = assertThrows(ChatException.class,
                () -> service.chatear("application/json", "{\"mensaje\":\"hola\"}", "ip-c"));
        assertEquals(429, ex.getStatus());
    }

    // ---- SEC-002: TtlCache con expiracion, no-cache de errores y single-flight ----

    @Test
    @DisplayName("SEC-002: TtlCache reutiliza valor vigente, expira tras TTL y no cachea excepciones")
    void ttlCacheRespetaExpiracionYNoCacheaErrores() throws Exception {
        AtomicLong reloj = new AtomicLong(10_000);
        TtlCache<String> cache = new TtlCache<>(5_000, reloj::get);
        AtomicInteger llamadas = new AtomicInteger();

        // Error transitorio no se cachea
        assertThrows(RepositoryException.class, () -> cache.getOrLoad(() -> {
            llamadas.incrementAndGet();
            throw new RepositoryException("fallo temporal");
        }));
        assertEquals(1, llamadas.get());

        // Primera carga exitosa
        assertEquals("v1", cache.getOrLoad(() -> {
            llamadas.incrementAndGet();
            return "v1";
        }));
        assertEquals(2, llamadas.get());

        // Dentro de TTL devuelve cache sin invocar loader
        reloj.addAndGet(4_999);
        assertEquals("v1", cache.getOrLoad(() -> {
            llamadas.incrementAndGet();
            return "v2";
        }));
        assertEquals(2, llamadas.get());

        // Expirado TTL recarga valor actualizado
        reloj.addAndGet(1);
        assertEquals("v2", cache.getOrLoad(() -> {
            llamadas.incrementAndGet();
            return "v2";
        }));
        assertEquals(3, llamadas.get());
    }

    @Test
    @DisplayName("SEC-002: TtlCache evita consultas simultaneas duplicadas bajo concurrencia")
    void ttlCacheDeduplicaCargasSimultaneas() throws Exception {
        TtlCache<String> cache = new TtlCache<>();
        AtomicInteger llamadas = new AtomicInteger();
        CountDownLatch inicio = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(6);
        try {
            List<Future<String>> futures = new ArrayList<>();
            for (int i = 0; i < 6; i++) {
                futures.add(pool.submit(() -> {
                    inicio.await();
                    return cache.getOrLoad(() -> {
                        llamadas.incrementAndGet();
                        Thread.sleep(40);
                        return "datos-firestore";
                    });
                }));
            }
            inicio.countDown();
            for (Future<String> f : futures) {
                assertEquals("datos-firestore", f.get());
            }
            assertEquals(1, llamadas.get(), "Solo debe ejecutarse una carga concurrente");
        } finally {
            pool.shutdownNow();
        }
    }

    // ---- SEC-003: SecurityHeadersFilter ----

    @Test
    @DisplayName("SEC-003: SecurityHeadersFilter aplica todas las cabeceras en HTML y CSP estricta en /api/*")
    void securityHeadersFilterAplicaCabecerasCorrectas() {
        Map<String, String> htmlHeaders = new HashMap<>();
        SecurityHeadersFilter.aplicarCabeceras("/index.html", "", htmlHeaders::put);
        assertEquals("nosniff", htmlHeaders.get("X-Content-Type-Options"));
        assertEquals("DENY", htmlHeaders.get("X-Frame-Options"));
        assertEquals("strict-origin-when-cross-origin", htmlHeaders.get("Referrer-Policy"));
        assertEquals(SecurityHeadersFilter.PERMISSIONS_POLICY, htmlHeaders.get("Permissions-Policy"));
        assertEquals(SecurityHeadersFilter.CSP_HTML, htmlHeaders.get("Content-Security-Policy"));

        Map<String, String> apiHeaders = new HashMap<>();
        SecurityHeadersFilter.aplicarCabeceras("/portfolio/api/perfil", "/portfolio", apiHeaders::put);
        assertEquals("nosniff", apiHeaders.get("X-Content-Type-Options"));
        assertEquals("DENY", apiHeaders.get("X-Frame-Options"));
        assertEquals(SecurityHeadersFilter.CSP_API, apiHeaders.get("Content-Security-Policy"));
    }
}
