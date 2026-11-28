package loanwise.api.util;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import loanwise.api.config.ApiConfig;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Reusable HTTP request/response helpers for com.sun.net.httpserver.HttpExchange.
 */
public final class HttpUtil {
    private HttpUtil() {
    }

    public static void applyStandardHeaders(HttpExchange exchange) {
        Headers headers = exchange.getResponseHeaders();
        headers.set("Content-Type", ApiConfig.CONTENT_TYPE_JSON);
        headers.set("Access-Control-Allow-Origin", ApiConfig.CORS_ALLOW_ORIGIN);
        headers.set("Access-Control-Allow-Methods", ApiConfig.CORS_ALLOW_METHODS);
        headers.set("Access-Control-Allow-Headers", ApiConfig.CORS_ALLOW_HEADERS);
        headers.set("Access-Control-Max-Age", ApiConfig.CORS_MAX_AGE);
    }

    public static void handlePreflight(HttpExchange exchange) throws IOException {
        applyStandardHeaders(exchange);
        exchange.sendResponseHeaders(204, -1);
        exchange.close();
    }

    public static String readRequestBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody();
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int total = 0;
            int read;
            while ((read = is.read(buffer)) != -1) {
                total += read;
                if (total > ApiConfig.MAX_REQUEST_BODY_BYTES) {
                    throw new IllegalArgumentException(
                            "Request body exceeds maximum size of " + ApiConfig.MAX_REQUEST_BODY_BYTES + " bytes."
                    );
                }
                baos.write(buffer, 0, read);
            }
            return baos.toString(StandardCharsets.UTF_8);
        }
    }

    /**
     * Checks whether the request URI matches the exact baseContext or a child path under baseContext/.
     */
    public static boolean matchesBaseContext(HttpExchange exchange, String baseContext) {
        String path = exchange.getRequestURI().getPath();
        if (path == null) {
            return false;
        }
        String normalized = path.endsWith("/") && path.length() > 1
                ? path.substring(0, path.length() - 1)
                : path;
        return normalized.equals(baseContext) || normalized.startsWith(baseContext + "/");
    }

    /**
     * Returns path segments relative to a base context path (e.g. "/api/applicants").
     */
    public static String[] extractRelativeSegments(HttpExchange exchange, String baseContext) {
        String path = exchange.getRequestURI().getPath();
        if (path == null) {
            return new String[0];
        }
        String normalized = path.endsWith("/") && path.length() > 1
                ? path.substring(0, path.length() - 1)
                : path;
        if (normalized.equals(baseContext) || !normalized.startsWith(baseContext + "/")) {
            return new String[0];
        }
        String remainder = normalized.substring(baseContext.length() + 1);
        if (remainder.isEmpty()) {
            return new String[0];
        }
        return remainder.split("/");
    }

    public static long parsePositiveId(String rawId, String paramName) {
        try {
            long id = Long.parseLong(rawId);
            if (id <= 0) {
                throw new IllegalArgumentException(paramName + " must be a positive integer.");
            }
            return id;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(paramName + " must be a valid integer.");
        }
    }

    public static void sendSuccess(HttpExchange exchange, int statusCode, String message, Object data)
            throws IOException {
        sendJson(exchange, statusCode, ApiResponse.ok(message, data));
    }

    public static void sendError(HttpExchange exchange, int statusCode, String message,
                                 String errorCode, String details) throws IOException {
        Map<String, Object> err = new LinkedHashMap<>();
        err.put("code", errorCode);
        err.put("details", details);
        sendJson(exchange, statusCode, ApiResponse.error(message, err));
    }

    public static void sendJson(HttpExchange exchange, int statusCode, ApiResponse response)
            throws IOException {
        applyStandardHeaders(exchange);
        byte[] bytes = JsonUtil.toJson(response).getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
