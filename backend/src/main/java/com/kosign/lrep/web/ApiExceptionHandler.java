package com.kosign.lrep.web;

import com.kosign.lrep.workspace.NoWorkspaceException;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Error bodies are {@code {"error": "..."}} as in the legacy, and never carry a stack trace, an exception name or a
 * value from the request (ADR-002 SC-02).
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    static final String MSG_INTERNAL = "Internal server error.";

    /** source: lrep-web src/lib/server/guard.ts:28-31 ({@code requireWorkspace}). */
    @ExceptionHandler(NoWorkspaceException.class)
    ResponseEntity<Map<String, String>> noWorkspace(NoWorkspaceException e) {
        return body(HttpStatus.CONFLICT, NoWorkspaceException.MESSAGE);
    }

    /**
     * Framework errors (404, 405, 415, unreadable body ...) keep their status with the standard reason phrase;
     * anything else is a 500. Only the exception class is logged: its message may hold request data.
     */
    @ExceptionHandler(Exception.class)
    ResponseEntity<Map<String, String>> any(Exception e) {
        if (e instanceof ErrorResponse er) {
            HttpStatusCode code = er.getStatusCode();
            HttpStatus known = HttpStatus.resolve(code.value());
            return body(code, known != null ? known.getReasonPhrase() + "." : "Request failed.");
        }
        log.error("Unhandled error: {}", e.getClass().getName());
        return body(HttpStatus.INTERNAL_SERVER_ERROR, MSG_INTERNAL);
    }

    private static ResponseEntity<Map<String, String>> body(HttpStatusCode status, String message) {
        return ResponseEntity.status(status).contentType(MediaType.APPLICATION_JSON).body(Map.of("error", message));
    }
}
