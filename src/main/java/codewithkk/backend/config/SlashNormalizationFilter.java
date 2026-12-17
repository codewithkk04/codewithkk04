package codewithkk.backend.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Collapses accidental double slashes in request paths (e.g. when a base URL
 * with a trailing slash is joined with an "/api/..." path). This keeps the
 * existing frontend working without changing route semantics.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class SlashNormalizationFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        String uri = request.getRequestURI();
        if (uri != null && uri.contains("//")) {
            String normalized = uri.replaceAll("/{2,}", "/");
            String query = request.getQueryString();
            String target = query == null ? normalized : normalized + "?" + query;
            RequestDispatcher dispatcher = request.getRequestDispatcher(target);
            dispatcher.forward(request, response);
            return;
        }

        filterChain.doFilter(request, response);
    }
}