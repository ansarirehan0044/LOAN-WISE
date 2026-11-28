package loanwise.api.handler;

import com.sun.net.httpserver.HttpExchange;
import loanwise.api.config.ApiConfig;
import loanwise.api.util.HttpUtil;
import loanwise.api.util.JsonUtil;
import loanwise.model.UnderwritingResult;
import loanwise.service.UnderwritingService;

import java.util.List;
import java.util.Map;

/**
 * REST handler for /api/underwriting endpoints.
 */
public class UnderwritingHandler extends BaseApiHandler {
    private static final String BASE_CONTEXT = ApiConfig.BASE_PATH + "/underwriting";
    private final UnderwritingService underwritingService = new UnderwritingService();

    @Override
    protected void doGet(HttpExchange exchange) throws Exception {
        String[] segments = requireValidPath(exchange, BASE_CONTEXT);
        if (segments == null) {
            return;
        }
        if (segments.length == 0) {
            List<UnderwritingResult> results = underwritingService.getAllUnderwritingResults();
            HttpUtil.sendSuccess(exchange, 200, "Underwriting results retrieved successfully", results);
            return;
        }
        if (segments.length == 1) {
            long id = HttpUtil.parsePositiveId(segments[0], "resultId");
            UnderwritingResult result = underwritingService.getUnderwritingResultById(id);
            if (result == null) {
                sendNotFound(exchange, "Underwriting result with ID " + id + " not found.");
                return;
            }
            HttpUtil.sendSuccess(exchange, 200, "Underwriting result retrieved successfully", result);
            return;
        }
        if (segments.length == 2 && "application".equals(segments[0])) {
            long applicationId = HttpUtil.parsePositiveId(segments[1], "applicationId");
            UnderwritingResult result = underwritingService.getUnderwritingResultByApplicationId(applicationId);
            if (result == null) {
                sendNotFound(exchange, "Underwriting result for application ID " + applicationId + " not found.");
                return;
            }
            HttpUtil.sendSuccess(exchange, 200, "Underwriting result retrieved successfully", result);
            return;
        }
        sendNotFound(exchange, "Unknown path under /api/underwriting.");
    }

    @Override
    protected void doPost(HttpExchange exchange) throws Exception {
        String[] segments = requireValidPath(exchange, BASE_CONTEXT);
        if (segments == null) {
            return;
        }
        if (segments.length != 0) {
            sendNotFound(exchange, "POST is only supported on /api/underwriting.");
            return;
        }
        Map<String, Object> body = readJsonBody(exchange);
        UnderwritingResult result = fromMap(body);
        long id = underwritingService.saveUnderwritingResult(result);
        UnderwritingResult created = underwritingService.getUnderwritingResultById(id);
        HttpUtil.sendSuccess(exchange, 201, "Underwriting result saved successfully",
                created != null ? created : result);
    }

    @Override
    protected void doPut(HttpExchange exchange) throws Exception {
        String[] segments = requireValidPath(exchange, BASE_CONTEXT);
        if (segments == null) {
            return;
        }
        if (segments.length != 1) {
            sendNotFound(exchange, "PUT requires /api/underwriting/{id}.");
            return;
        }
        long id = HttpUtil.parsePositiveId(segments[0], "resultId");
        Map<String, Object> body = readJsonBody(exchange);
        UnderwritingResult result = fromMap(body);
        result.setResultId(id);
        boolean updated = underwritingService.updateUnderwritingResult(result);
        if (!updated) {
            sendNotFound(exchange, "Underwriting result with ID " + id + " not found.");
            return;
        }
        UnderwritingResult refreshed = underwritingService.getUnderwritingResultById(id);
        HttpUtil.sendSuccess(exchange, 200, "Underwriting result updated successfully",
                refreshed != null ? refreshed : result);
    }

    @Override
    protected void doDelete(HttpExchange exchange) throws Exception {
        String[] segments = requireValidPath(exchange, BASE_CONTEXT);
        if (segments == null) {
            return;
        }
        if (segments.length != 1) {
            sendNotFound(exchange, "DELETE requires /api/underwriting/{id}.");
            return;
        }
        long id = HttpUtil.parsePositiveId(segments[0], "resultId");
        boolean deleted = underwritingService.deleteUnderwritingResult(id);
        if (!deleted) {
            sendNotFound(exchange, "Underwriting result with ID " + id + " not found.");
            return;
        }
        sendDeleted(exchange, "Underwriting result", id);
    }

    private UnderwritingResult fromMap(Map<String, Object> map) {
        UnderwritingResult r = new UnderwritingResult();
        r.setApplicationId(JsonUtil.requireLong(map, "applicationId"));
        if (map.containsKey("underwritingVersion")) {
            r.setUnderwritingVersion(JsonUtil.getString(map, "underwritingVersion"));
        }
        r.setScore(JsonUtil.requireInt(map, "score"));
        r.setCategory(JsonUtil.getString(map, "category"));
        r.setChanceText(JsonUtil.getString(map, "chanceText"));
        if (map.containsKey("coApplicantStatus")) {
            r.setCoApplicantStatus(JsonUtil.getString(map, "coApplicantStatus"));
        }
        r.setMetricsJson(JsonUtil.getJsonText(map, "metricsJson"));
        r.setFactorsJson(JsonUtil.getJsonText(map, "factorsJson"));
        r.setPenaltiesJson(JsonUtil.getJsonText(map, "penaltiesJson"));
        r.setHardStopsJson(JsonUtil.getJsonText(map, "hardStopsJson"));
        r.setPolicyNotesJson(JsonUtil.getJsonText(map, "policyNotesJson"));
        r.setResultDate(JsonUtil.getDateTime(map, "resultDate"));
        return r;
    }
}
