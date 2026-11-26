package portfolio.config;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.function.BiConsumer;

/**
 * Aplica cabeceras de seguridad HTTP tanto a paginas HTML/estaticos como a endpoints /api/*.
 * Compatible con Jakarta Servlet 6 y Apache Tomcat 10.1.
 */
@WebFilter(filterName = "SecurityHeadersFilter", urlPatterns = "/*")
public class SecurityHeadersFilter implements Filter {

    public static final String CSP_HTML =
            "default-src 'self'; "
            + "script-src 'self'; "
            + "style-src 'self' 'unsafe-inline' https://fonts.googleapis.com https://cdnjs.cloudflare.com; "
            + "font-src 'self' https://fonts.gstatic.com https://cdnjs.cloudflare.com; "
            + "img-src 'self' data:; "
            + "connect-src 'self'; "
            + "object-src 'none'; "
            + "base-uri 'self'; "
            + "frame-ancestors 'none'; "
            + "form-action 'self'";

    public static final String CSP_API = "default-src 'none'; frame-ancestors 'none'";

    public static final String PERMISSIONS_POLICY = "geolocation=(), microphone=(), camera=()";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (request instanceof HttpServletRequest req && response instanceof HttpServletResponse resp) {
            aplicarCabeceras(req.getRequestURI(), req.getContextPath(), resp::setHeader);
        }
        chain.doFilter(request, response);
    }

    public static void aplicarCabeceras(String uri, String contextPath, BiConsumer<String, String> setHeader) {
        setHeader.accept("X-Content-Type-Options", "nosniff");
        setHeader.accept("X-Frame-Options", "DENY");
        setHeader.accept("Referrer-Policy", "strict-origin-when-cross-origin");
        setHeader.accept("Permissions-Policy", PERMISSIONS_POLICY);

        String ctx = contextPath == null ? "" : contextPath;
        String safeUri = uri == null ? "" : uri;
        boolean esApi = safeUri.startsWith(ctx + "/api/");
        setHeader.accept("Content-Security-Policy", esApi ? CSP_API : CSP_HTML);
    }
}
