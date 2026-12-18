package com.kosign.lrep.web;

import com.kosign.lrep.workspace.JsJson;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Applies {@link LoopbackRequestGuard} to every request it is registered for (the API and the actuator), before any
 * controller runs. ADR-002 SC-06, TM-001, TM-002.
 *
 * <p>Refusals are logged with the method, the path and the reason only: never header values, which can carry a
 * person's details (ADR-002 SC-02).
 */
public class LoopbackRequestFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(LoopbackRequestFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        LoopbackRequestGuard.Refusal refusal = LoopbackRequestGuard.check(
                request.getHeader("Host"),
                request.getHeader("Origin"),
                request.getHeader("Content-Type"),
                LoopbackRequestGuard.isMutating(request.getMethod()));
        if (refusal == null) {
            chain.doFilter(request, response);
            return;
        }
        log.warn("Request refused: {} {} -> {}", request.getMethod(), request.getRequestURI(), refusal.status());
        writeError(response, refusal.status(), refusal.message());
    }

    /** Writes {@code {"error": message}} as JSON, as the legacy's {@code NextResponse.json} does. */
    static void writeError(HttpServletResponse response, int status, String message) throws IOException {
        response.resetBuffer();
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write("{\"error\":" + JsJson.quote(message) + "}");
        response.flushBuffer();
    }
}
