package loanwise.api.handler;

import com.sun.net.httpserver.HttpExchange;
import loanwise.api.config.ApiConfig;
import loanwise.api.util.HttpUtil;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Infrastructure health-check endpoint (GET /api/health) with no database dependency.
 */
public class HealthCheckHandler extends BaseApiHandler {

    @Override
    protected void doGet(HttpExchange exchange) throws IOException {
        String[] segments = requireValidPath(exchange, ApiConfig.BASE_PATH + "/health");
        if (segments == null) {
            return;
        }
        if (segments.length > 0) {
            sendNotFound(exchange, "Unknown path under /api/health.");
            return;
        }
        Map<String, Object> status = new LinkedHashMap<>();
        status.put("status", "UP");
        status.put("service", "LoanWise API");
        status.put("version", "v3");
        status.put("baseUrl", ApiConfig.BASE_URL);
        status.put("timestamp", LocalDateTime.now());
        HttpUtil.sendSuccess(exchange, 200, "LoanWise API server is running", status);
    }
}
