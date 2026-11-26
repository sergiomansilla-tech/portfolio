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
import java.util.Locale;

/**
 * Fuerza la revalidacion de HTML, JS y CSS para evitar que los navegadores sirvan
 * copias obsoletas desde cache heuristica tras un redespliegue.
 */
@WebFilter(filterName = "CacheControlFilter", urlPatterns = "/*")
public class CacheControlFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (request instanceof HttpServletRequest req && response instanceof HttpServletResponse resp) {
            String method = req.getMethod();
            if ("GET".equalsIgnoreCase(method) || "HEAD".equalsIgnoreCase(method)) {
                String uri = req.getRequestURI();
                String contextPath = req.getContextPath();
                String apiPrefix = contextPath + "/api/";
                if (!uri.startsWith(apiPrefix)) {
                    String lower = uri.toLowerCase(Locale.ROOT);
                    if (uri.equals(contextPath) || lower.endsWith("/")
                            || lower.endsWith(".html") || lower.endsWith(".js") || lower.endsWith(".css")) {
                        resp.setHeader("Cache-Control", "no-cache");
                    }
                }
            }
        }
        chain.doFilter(request, response);
    }
}
