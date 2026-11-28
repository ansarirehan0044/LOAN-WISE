package loanwise.api.handler;

import com.sun.net.httpserver.HttpExchange;
import loanwise.api.config.ApiConfig;
import loanwise.api.util.HttpUtil;
import loanwise.api.util.JsonUtil;
import loanwise.model.EmploymentDetails;
import loanwise.service.EmploymentService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * REST handler for /api/employment endpoints.
 */
public class EmploymentHandler extends BaseApiHandler {
    private static final String BASE_CONTEXT = ApiConfig.BASE_PATH + "/employment";
    private final EmploymentService employmentService = new EmploymentService();

    @Override
    protected void doGet(HttpExchange exchange) throws Exception {
        String[] segments = requireValidPath(exchange, BASE_CONTEXT);
        if (segments == null) {
            return;
        }
        if (segments.length == 0) {
            List<EmploymentDetails> list = employmentService.getAllEmploymentDetails();
            HttpUtil.sendSuccess(exchange, 200, "Employment details retrieved successfully", list);
            return;
        }
        if (segments.length == 1) {
            long id = HttpUtil.parsePositiveId(segments[0], "employmentId");
            EmploymentDetails details = employmentService.getEmploymentDetailsById(id);
            if (details == null) {
                sendNotFound(exchange, "Employment details with ID " + id + " not found.");
                return;
            }
            HttpUtil.sendSuccess(exchange, 200, "Employment details retrieved successfully", details);
            return;
        }
        if (segments.length == 2 && "application".equals(segments[0])) {
            long applicationId = HttpUtil.parsePositiveId(segments[1], "applicationId");
            EmploymentDetails details = employmentService.getEmploymentDetailsByApplicationId(applicationId);
            if (details == null) {
                sendNotFound(exchange, "Employment details for application ID " + applicationId + " not found.");
                return;
            }
            HttpUtil.sendSuccess(exchange, 200, "Employment details retrieved successfully", details);
            return;
        }
        sendNotFound(exchange, "Unknown path under /api/employment.");
    }

    @Override
    protected void doPost(HttpExchange exchange) throws Exception {
        String[] segments = requireValidPath(exchange, BASE_CONTEXT);
        if (segments == null) {
            return;
        }
        if (segments.length != 0) {
            sendNotFound(exchange, "POST is only supported on /api/employment.");
            return;
        }
        Map<String, Object> body = readJsonBody(exchange);
        EmploymentDetails details = fromMap(body);
        long id = employmentService.addEmploymentDetails(details);
        EmploymentDetails created = employmentService.getEmploymentDetailsById(id);
        HttpUtil.sendSuccess(exchange, 201, "Employment details created successfully",
                created != null ? created : details);
    }

    @Override
    protected void doPut(HttpExchange exchange) throws Exception {
        String[] segments = requireValidPath(exchange, BASE_CONTEXT);
        if (segments == null) {
            return;
        }
        if (segments.length != 1) {
            sendNotFound(exchange, "PUT requires /api/employment/{id}.");
            return;
        }
        long id = HttpUtil.parsePositiveId(segments[0], "employmentId");
        Map<String, Object> body = readJsonBody(exchange);
        EmploymentDetails details = fromMap(body);
        details.setEmploymentId(id);
        boolean updated = employmentService.updateEmploymentDetails(details);
        if (!updated) {
            sendNotFound(exchange, "Employment details with ID " + id + " not found.");
            return;
        }
        EmploymentDetails refreshed = employmentService.getEmploymentDetailsById(id);
        HttpUtil.sendSuccess(exchange, 200, "Employment details updated successfully",
                refreshed != null ? refreshed : details);
    }

    @Override
    protected void doDelete(HttpExchange exchange) throws Exception {
        String[] segments = requireValidPath(exchange, BASE_CONTEXT);
        if (segments == null) {
            return;
        }
        if (segments.length != 1) {
            sendNotFound(exchange, "DELETE requires /api/employment/{id}.");
            return;
        }
        long id = HttpUtil.parsePositiveId(segments[0], "employmentId");
        boolean deleted = employmentService.deleteEmploymentDetails(id);
        if (!deleted) {
            sendNotFound(exchange, "Employment details with ID " + id + " not found.");
            return;
        }
        sendDeleted(exchange, "Employment details", id);
    }

    private EmploymentDetails fromMap(Map<String, Object> map) {
        EmploymentDetails e = new EmploymentDetails();
        e.setApplicationId(JsonUtil.requireLong(map, "applicationId"));
        if (map.containsKey("employmentType")) {
            e.setEmploymentType(JsonUtil.getString(map, "employmentType"));
        }
        if (map.containsKey("employerCategory")) {
            e.setEmployerCategory(JsonUtil.getString(map, "employerCategory"));
        }
        e.setCurrentJobYears(decimalOrZero(map, "currentJobYears"));
        e.setTotalWorkTenureYears(decimalOrZero(map, "totalWorkTenureYears"));
        e.setMonthlyIncome(decimalOrZero(map, "monthlyIncome"));
        e.setOtherIncome(decimalOrZero(map, "otherIncome"));
        e.setBusinessVintageYears(decimalOrZero(map, "businessVintageYears"));
        e.setAnnualTurnover(decimalOrZero(map, "annualTurnover"));
        e.setNetProfitMargin(decimalOrZero(map, "netProfitMargin"));
        e.setItrGrowthYoy(decimalOrZero(map, "itrGrowthYoy"));
        return e;
    }

    private BigDecimal decimalOrZero(Map<String, Object> map, String key) {
        BigDecimal value = JsonUtil.getBigDecimal(map, key);
        return value != null ? value : BigDecimal.ZERO;
    }
}
