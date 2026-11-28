package loanwise.api.handler;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import loanwise.api.util.HttpUtil;
import loanwise.api.util.JsonParseException;
import loanwise.api.util.JsonUtil;

import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Base HttpHandler providing CORS headers, method dispatch, and centralized JSON error handling.
 */
public abstract class BaseApiHandler implements HttpHandler {

    @Override
    public final void handle(HttpExchange exchange) throws IOException {
        try {
            String method = exchange.getRequestMethod();
            if ("OPTIONS".equalsIgnoreCase(method)) {
                HttpUtil.handlePreflight(exchange);
                return;
            }
            switch (method.toUpperCase()) {
                case "GET" -> doGet(exchange);
                case "POST" -> doPost(exchange);
                case "PUT" -> doPut(exchange);
                case "DELETE" -> doDelete(exchange);
                default -> methodNotAllowed(exchange, method);
            }
        } catch (JsonParseException ex) {
            HttpUtil.sendError(exchange, 400, "Malformed JSON request", "BAD_REQUEST", ex.getMessage());
        } catch (IllegalArgumentException ex) {
            String msg = ex.getMessage() != null ? ex.getMessage() : "Invalid request data.";
            if (msg.toLowerCase().contains("already exist")) {
                HttpUtil.sendError(exchange, 409, "Conflict", "CONFLICT", msg);
            } else {
                HttpUtil.sendError(exchange, 400, "Invalid request data", "VALIDATION_ERROR", msg);
            }
        } catch (SQLException ex) {
            if ("23000".equals(ex.getSQLState())) {
                if (ex.getErrorCode() == 1062) {
                    HttpUtil.sendError(exchange, 409, "Duplicate record", "CONFLICT",
                            "A conflicting record already exists.");
                } else {
                    HttpUtil.sendError(exchange, 400, "Constraint violation", "CONSTRAINT_VIOLATION",
                            "Referenced record does not exist or constraint check failed.");
                }
            } else if ("22032".equals(ex.getSQLState()) || "22001".equals(ex.getSQLState())) {
                HttpUtil.sendError(exchange, 400, "Invalid field data or JSON", "INVALID_JSON_VALUE",
                        "Invalid JSON syntax or field value length.");
            } else {
                String safeDetails = "Database operation failed (SQLState: " + ex.getSQLState() + ").";
                HttpUtil.sendError(exchange, 500, "Database error", "DATABASE_ERROR", safeDetails);
            }
        } catch (Exception ex) {
            HttpUtil.sendError(exchange, 500, "Internal server error", "INTERNAL_ERROR",
                    "An unexpected server error occurred.");
        }
    }

    protected void doGet(HttpExchange exchange) throws Exception {
        methodNotAllowed(exchange, "GET");
    }

    protected void doPost(HttpExchange exchange) throws Exception {
        methodNotAllowed(exchange, "POST");
    }

    protected void doPut(HttpExchange exchange) throws Exception {
        methodNotAllowed(exchange, "PUT");
    }

    protected void doDelete(HttpExchange exchange) throws Exception {
        methodNotAllowed(exchange, "DELETE");
    }

    protected void methodNotAllowed(HttpExchange exchange, String method) throws IOException {
        HttpUtil.sendError(exchange, 405, "Method not allowed", "METHOD_NOT_ALLOWED",
                "HTTP method " + method + " is not supported on this endpoint.");
    }

    protected String[] requireValidPath(HttpExchange exchange, String baseContext) throws IOException {
        if (!HttpUtil.matchesBaseContext(exchange, baseContext)) {
            sendNotFound(exchange, "No endpoint found at path: " + exchange.getRequestURI().getPath());
            return null;
        }
        return HttpUtil.extractRelativeSegments(exchange, baseContext);
    }

    protected Map<String, Object> readJsonBody(HttpExchange exchange) throws IOException {
        String body = HttpUtil.readRequestBody(exchange);
        return JsonUtil.parseObject(body);
    }

    protected void sendNotFound(HttpExchange exchange, String details) throws IOException {
        HttpUtil.sendError(exchange, 404, "Resource not found", "NOT_FOUND", details);
    }

    protected void sendDeleted(HttpExchange exchange, String resourceName, long id) throws IOException {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("deleted", true);
        data.put("id", id);
        HttpUtil.sendSuccess(exchange, 200, resourceName + " deleted successfully", data);
    }
}
