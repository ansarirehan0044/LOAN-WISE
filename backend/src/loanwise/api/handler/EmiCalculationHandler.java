package loanwise.api.handler;

import com.sun.net.httpserver.HttpExchange;
import loanwise.api.config.ApiConfig;
import loanwise.api.util.HttpUtil;
import loanwise.api.util.JsonUtil;
import loanwise.model.EmiCalculation;
import loanwise.service.EmiCalculationService;

import java.util.List;
import java.util.Map;

/**
 * REST handler for /api/emi endpoints.
 */
public class EmiCalculationHandler extends BaseApiHandler {
    private static final String BASE_CONTEXT = ApiConfig.BASE_PATH + "/emi";
    private final EmiCalculationService emiService = new EmiCalculationService();

    @Override
    protected void doGet(HttpExchange exchange) throws Exception {
        String[] segments = requireValidPath(exchange, BASE_CONTEXT);
        if (segments == null) {
            return;
        }
        if (segments.length == 0) {
            List<EmiCalculation> list = emiService.getAllEmiCalculations();
            HttpUtil.sendSuccess(exchange, 200, "EMI calculations retrieved successfully", list);
            return;
        }
        if (segments.length == 1) {
            long id = HttpUtil.parsePositiveId(segments[0], "calculationId");
            EmiCalculation calc = emiService.getEmiCalculationById(id);
            if (calc == null) {
                sendNotFound(exchange, "EMI calculation with ID " + id + " not found.");
                return;
            }
            HttpUtil.sendSuccess(exchange, 200, "EMI calculation retrieved successfully", calc);
            return;
        }
        if (segments.length == 2 && "application".equals(segments[0])) {
            long applicationId = HttpUtil.parsePositiveId(segments[1], "applicationId");
            EmiCalculation calc = emiService.getEmiCalculationByApplicationId(applicationId);
            if (calc == null) {
                sendNotFound(exchange, "EMI calculation for application ID " + applicationId + " not found.");
                return;
            }
            HttpUtil.sendSuccess(exchange, 200, "EMI calculation retrieved successfully", calc);
            return;
        }
        sendNotFound(exchange, "Unknown path under /api/emi.");
    }

    @Override
    protected void doPost(HttpExchange exchange) throws Exception {
        String[] segments = requireValidPath(exchange, BASE_CONTEXT);
        if (segments == null) {
            return;
        }
        if (segments.length != 0) {
            sendNotFound(exchange, "POST is only supported on /api/emi.");
            return;
        }
        Map<String, Object> body = readJsonBody(exchange);
        EmiCalculation calc = fromMap(body);
        long id = emiService.saveEmiCalculation(calc);
        EmiCalculation created = emiService.getEmiCalculationById(id);
        HttpUtil.sendSuccess(exchange, 201, "EMI calculation saved successfully",
                created != null ? created : calc);
    }

    @Override
    protected void doPut(HttpExchange exchange) throws Exception {
        String[] segments = requireValidPath(exchange, BASE_CONTEXT);
        if (segments == null) {
            return;
        }
        if (segments.length != 1) {
            sendNotFound(exchange, "PUT requires /api/emi/{id}.");
            return;
        }
        long id = HttpUtil.parsePositiveId(segments[0], "calculationId");
        Map<String, Object> body = readJsonBody(exchange);
        EmiCalculation calc = fromMap(body);
        calc.setCalculationId(id);
        boolean updated = emiService.updateEmiCalculation(calc);
        if (!updated) {
            sendNotFound(exchange, "EMI calculation with ID " + id + " not found.");
            return;
        }
        EmiCalculation refreshed = emiService.getEmiCalculationById(id);
        HttpUtil.sendSuccess(exchange, 200, "EMI calculation updated successfully",
                refreshed != null ? refreshed : calc);
    }

    @Override
    protected void doDelete(HttpExchange exchange) throws Exception {
        String[] segments = requireValidPath(exchange, BASE_CONTEXT);
        if (segments == null) {
            return;
        }
        if (segments.length != 1) {
            sendNotFound(exchange, "DELETE requires /api/emi/{id}.");
            return;
        }
        long id = HttpUtil.parsePositiveId(segments[0], "calculationId");
        boolean deleted = emiService.deleteEmiCalculation(id);
        if (!deleted) {
            sendNotFound(exchange, "EMI calculation with ID " + id + " not found.");
            return;
        }
        sendDeleted(exchange, "EMI calculation", id);
    }

    private EmiCalculation fromMap(Map<String, Object> map) {
        EmiCalculation c = new EmiCalculation();
        c.setApplicationId(JsonUtil.requireLong(map, "applicationId"));
        c.setLoanAmount(JsonUtil.getBigDecimal(map, "loanAmount"));
        c.setInterestRate(JsonUtil.getBigDecimal(map, "interestRate"));
        c.setTenureYears(JsonUtil.getBigDecimal(map, "tenureYears"));
        c.setEmi(JsonUtil.getBigDecimal(map, "emi"));
        c.setTotalInterest(JsonUtil.getBigDecimal(map, "totalInterest"));
        c.setTotalPayment(JsonUtil.getBigDecimal(map, "totalPayment"));
        c.setCalculationDate(JsonUtil.getDateTime(map, "calculationDate"));
        return c;
    }
}
