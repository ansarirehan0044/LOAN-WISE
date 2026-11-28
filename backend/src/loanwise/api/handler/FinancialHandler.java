package loanwise.api.handler;

import com.sun.net.httpserver.HttpExchange;
import loanwise.api.config.ApiConfig;
import loanwise.api.util.HttpUtil;
import loanwise.api.util.JsonUtil;
import loanwise.model.FinancialDetails;
import loanwise.service.FinancialService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * REST handler for /api/financial endpoints.
 */
public class FinancialHandler extends BaseApiHandler {
    private static final String BASE_CONTEXT = ApiConfig.BASE_PATH + "/financial";
    private final FinancialService financialService = new FinancialService();

    @Override
    protected void doGet(HttpExchange exchange) throws Exception {
        String[] segments = requireValidPath(exchange, BASE_CONTEXT);
        if (segments == null) {
            return;
        }
        if (segments.length == 0) {
            List<FinancialDetails> list = financialService.getAllFinancialDetails();
            HttpUtil.sendSuccess(exchange, 200, "Financial details retrieved successfully", list);
            return;
        }
        if (segments.length == 1) {
            long id = HttpUtil.parsePositiveId(segments[0], "financialId");
            FinancialDetails details = financialService.getFinancialDetailsById(id);
            if (details == null) {
                sendNotFound(exchange, "Financial details with ID " + id + " not found.");
                return;
            }
            HttpUtil.sendSuccess(exchange, 200, "Financial details retrieved successfully", details);
            return;
        }
        if (segments.length == 2 && "application".equals(segments[0])) {
            long applicationId = HttpUtil.parsePositiveId(segments[1], "applicationId");
            FinancialDetails details = financialService.getFinancialDetailsByApplicationId(applicationId);
            if (details == null) {
                sendNotFound(exchange, "Financial details for application ID " + applicationId + " not found.");
                return;
            }
            HttpUtil.sendSuccess(exchange, 200, "Financial details retrieved successfully", details);
            return;
        }
        sendNotFound(exchange, "Unknown path under /api/financial.");
    }

    @Override
    protected void doPost(HttpExchange exchange) throws Exception {
        String[] segments = requireValidPath(exchange, BASE_CONTEXT);
        if (segments == null) {
            return;
        }
        if (segments.length != 0) {
            sendNotFound(exchange, "POST is only supported on /api/financial.");
            return;
        }
        Map<String, Object> body = readJsonBody(exchange);
        FinancialDetails details = fromMap(body);
        long id = financialService.addFinancialDetails(details);
        FinancialDetails created = financialService.getFinancialDetailsById(id);
        HttpUtil.sendSuccess(exchange, 201, "Financial details created successfully",
                created != null ? created : details);
    }

    @Override
    protected void doPut(HttpExchange exchange) throws Exception {
        String[] segments = requireValidPath(exchange, BASE_CONTEXT);
        if (segments == null) {
            return;
        }
        if (segments.length != 1) {
            sendNotFound(exchange, "PUT requires /api/financial/{id}.");
            return;
        }
        long id = HttpUtil.parsePositiveId(segments[0], "financialId");
        Map<String, Object> body = readJsonBody(exchange);
        FinancialDetails details = fromMap(body);
        details.setFinancialId(id);
        boolean updated = financialService.updateFinancialDetails(details);
        if (!updated) {
            sendNotFound(exchange, "Financial details with ID " + id + " not found.");
            return;
        }
        FinancialDetails refreshed = financialService.getFinancialDetailsById(id);
        HttpUtil.sendSuccess(exchange, 200, "Financial details updated successfully",
                refreshed != null ? refreshed : details);
    }

    @Override
    protected void doDelete(HttpExchange exchange) throws Exception {
        String[] segments = requireValidPath(exchange, BASE_CONTEXT);
        if (segments == null) {
            return;
        }
        if (segments.length != 1) {
            sendNotFound(exchange, "DELETE requires /api/financial/{id}.");
            return;
        }
        long id = HttpUtil.parsePositiveId(segments[0], "financialId");
        boolean deleted = financialService.deleteFinancialDetails(id);
        if (!deleted) {
            sendNotFound(exchange, "Financial details with ID " + id + " not found.");
            return;
        }
        sendDeleted(exchange, "Financial details", id);
    }

    private FinancialDetails fromMap(Map<String, Object> map) {
        FinancialDetails f = new FinancialDetails();
        f.setApplicationId(JsonUtil.requireLong(map, "applicationId"));
        f.setMonthlyRent(decimalOrZero(map, "monthlyRent"));
        f.setDependents(intOrZero(map, "dependents"));
        f.setExistingEmi(decimalOrZero(map, "existingEmi"));
        f.setCreditCardEmi(decimalOrZero(map, "creditCardEmi"));
        f.setOtherFixedObligations(decimalOrZero(map, "otherFixedObligations"));
        f.setActiveLoansCount(intOrZero(map, "activeLoansCount"));
        if (map.containsKey("defaultHistory")) {
            f.setDefaultHistory(JsonUtil.getString(map, "defaultHistory"));
        }
        Boolean hasCo = JsonUtil.getBoolean(map, "hasCoApplicant");
        if (hasCo != null) {
            f.setHasCoApplicant(hasCo);
        }
        f.setCoApplicantMonthlyIncome(decimalOrZero(map, "coApplicantMonthlyIncome"));
        if (map.containsKey("coApplicantCreditScore")) {
            f.setCoApplicantCreditScore(JsonUtil.getInteger(map, "coApplicantCreditScore"));
        }
        if (map.containsKey("coApplicantDefaultHistory")) {
            f.setCoApplicantDefaultHistory(JsonUtil.getString(map, "coApplicantDefaultHistory"));
        }
        return f;
    }

    private BigDecimal decimalOrZero(Map<String, Object> map, String key) {
        BigDecimal value = JsonUtil.getBigDecimal(map, key);
        return value != null ? value : BigDecimal.ZERO;
    }

    private int intOrZero(Map<String, Object> map, String key) {
        Integer value = JsonUtil.getInteger(map, key);
        return value != null ? value : 0;
    }
}
