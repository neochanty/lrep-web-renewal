package com.kosign.lrep.web;

import java.net.URI;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * The legacy request guard ({@code checkRequest}) as a pure function, so it can be tested without a server.
 *
 * <p>The console can run agents and write files on this machine, so every API call must come from this machine's
 * browser: Host must be loopback (blocks DNS rebinding) and state-changing calls must carry a same-origin Origin
 * header and a JSON body (blocks cross-site requests).
 *
 * <p>source: lrep-web src/lib/server/guard.ts:5-26 (status codes and messages copied unchanged; ADR-002 SC-06).
 */
public final class LoopbackRequestGuard {

    /** source: guard.ts:5. */
    private static final Set<String> LOCAL = Set.of("localhost", "127.0.0.1", "::1");

    private static final Pattern PORT_SUFFIX = Pattern.compile(":\\d+$");
    private static final Pattern IPV6_BRACKETS = Pattern.compile("^\\[|\\]$");

    /** source: guard.ts:15. */
    public static final String MSG_NOT_LOCAL = "LREP only accepts requests on localhost.";
    /** source: guard.ts:20. */
    public static final String MSG_CROSS_ORIGIN = "Cross-origin request refused.";
    /** source: guard.ts:21. */
    public static final String MSG_JSON_REQUIRED = "JSON body required.";

    /** A refusal: HTTP status and the legacy error message (body {@code {"error": message}}). */
    public record Refusal(int status, String message) {
    }

    private LoopbackRequestGuard() {
    }

    /**
     * Checks one request. source: guard.ts:12-26.
     *
     * @param host the {@code Host} header (may be null)
     * @param origin the {@code Origin} header (may be null)
     * @param contentType the {@code Content-Type} header (may be null)
     * @param mutating true for state-changing methods
     * @return the refusal, or null when the request may go on
     */
    public static Refusal check(String host, String origin, String contentType, boolean mutating) {
        String h = host == null ? "" : host;
        String hostname = IPV6_BRACKETS.matcher(PORT_SUFFIX.matcher(h).replaceFirst("")).replaceAll("");
        if (!LOCAL.contains(hostname)) {
            return new Refusal(403, MSG_NOT_LOCAL);
        }
        if (mutating) {
            if (origin == null || origin.isEmpty() || !h.equals(urlHost(origin))) {
                return new Refusal(403, MSG_CROSS_ORIGIN);
            }
            // source: guard.ts:21 — a substring test, as in the legacy (case-sensitive)
            if (contentType == null || !contentType.contains("application/json")) {
                return new Refusal(415, MSG_JSON_REQUIRED);
            }
        }
        return null;
    }

    /** True for methods that change state. Legacy routes pass {@code mutating=true} for every POST/PUT/PATCH/DELETE. */
    public static boolean isMutating(String method) {
        return switch (method == null ? "" : method.toUpperCase(Locale.ROOT)) {
            case "GET", "HEAD", "OPTIONS", "TRACE" -> false;
            default -> true;
        };
    }

    /**
     * The WHATWG {@code URL.host} of an origin: lower-case host name plus the port when it is not the scheme's
     * default. Returns null when the origin cannot be parsed (the legacy's {@code new URL} throws, so the request is
     * refused).
     */
    static String urlHost(String origin) {
        try {
            URI u = new URI(origin);
            String scheme = u.getScheme();
            String hostPart = u.getHost();
            if (scheme == null || hostPart == null) {
                return null;
            }
            String s = scheme.toLowerCase(Locale.ROOT);
            int port = u.getPort();
            boolean defaultPort = port == -1
                    || ("http".equals(s) || "ws".equals(s)) && port == 80
                    || ("https".equals(s) || "wss".equals(s)) && port == 443;
            String name = hostPart.toLowerCase(Locale.ROOT);
            return defaultPort ? name : name + ":" + port;
        } catch (Exception e) {
            return null;
        }
    }
}
