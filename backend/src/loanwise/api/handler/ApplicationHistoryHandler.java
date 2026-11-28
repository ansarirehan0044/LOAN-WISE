package loanwise.api.handler;

import com.sun.net.httpserver.HttpExchange;
import loanwise.api.config.ApiConfig;
import loanwise.api.util.HttpUtil;
import loanwise.api.util.JsonUtil;
import loanwise.model.ApplicationHistory;
import loanwise.service.ApplicationHistoryService;

import java.util.List;
import java.util.Map;

/**
 * Append-only REST handler for /api/application-history endpoints.
 */
public class ApplicationHistoryHandler extends BaseApiHandler {
    private static final String BASE_CONTEXT = ApiConfig.BASE_PATH + "/application-history";
    private final ApplicationHistoryService historyService = new ApplicationHistoryService();

    @Override
    protected void doGet(HttpExchange exchange) throws Exception {
        String[] segments = requireValidPath(exchange, BASE_CONTEXT);
        if (segments == null) {
            return;
        }
        if (segments.length == 0) {
            List<ApplicationHistory> entries = historyService.getAllApplicationHistory();
            HttpUtil.sendSuccess(exchange, 200, "Application history retrieved successfully", entries);
            return;
        }
        if (segments.length == 1) {
            long id = HttpUtil.parsePositiveId(segments[0], "historyId");
            ApplicationHistory entry = historyService.getApplicationHistoryById(id);
            if (entry == null) {
                sendNotFound(exchange, "Application history with ID " + id + " not found.");
                return;
            }
            HttpUtil.sendSuccess(exchange, 200, "Application history retrieved successfully", entry);
            return;
        }
        if (segments.length == 2 && "application".equals(segments[0])) {
            long applicationId = HttpUtil.parsePositiveId(segments[1], "applicationId");
            List<ApplicationHistory> entries = historyService.getHistoryByApplicationId(applicationId);
            HttpUtil.sendSuccess(exchange, 200, "Application history retrieved successfully", entries);
            return;
        }
        sendNotFound(exchange, "Unknown path under /api/application-history.");
    }

    @Override
    protected void doPost(HttpExchange exchange) throws Exception {
        String[] segments = requireValidPath(exchange, BASE_CONTEXT);
        if (segments == null) {
            return;
        }
        if (segments.length != 0) {
            sendNotFound(exchange, "POST is only supported on /api/application-history.");
            return;
        }
        Map<String, Object> body = readJsonBody(exchange);
        ApplicationHistory history = fromMap(body);
        long id = historyService.addApplicationHistory(history);
        ApplicationHistory created = historyService.getApplicationHistoryById(id);
        HttpUtil.sendSuccess(exchange, 201, "Application history recorded successfully",
                created != null ? created : history);
    }

    private ApplicationHistory fromMap(Map<String, Object> map) {
        ApplicationHistory h = new ApplicationHistory();
        h.setApplicationId(JsonUtil.requireLong(map, "applicationId"));
        h.setActionDescription(JsonUtil.getString(map, "actionDescription"));
        h.setPreviousStatus(JsonUtil.getString(map, "previousStatus"));
        h.setNewStatus(JsonUtil.getString(map, "newStatus"));
        h.setActionTimestamp(JsonUtil.getDateTime(map, "actionTimestamp"));
        return h;
    }
}
