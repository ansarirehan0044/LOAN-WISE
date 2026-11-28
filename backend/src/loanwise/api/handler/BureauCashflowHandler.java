package loanwise.api.handler;

import com.sun.net.httpserver.HttpExchange;
import loanwise.api.config.ApiConfig;
import loanwise.api.util.HttpUtil;
import loanwise.api.util.JsonUtil;
import loanwise.model.BureauCashflowDetails;
import loanwise.service.BureauCashflowService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * REST handler for /api/bureau-cashflow endpoints.
 */
public class BureauCashflowHandler extends BaseApiHandler {
    private static final String BASE_CONTEXT = ApiConfig.BASE_PATH + "/bureau-cashflow";
    private final BureauCashflowService bureauService = new BureauCashflowService();

    @Override
    protected void doGet(HttpExchange exchange) throws Exception {
        String[] segments = requireValidPath(exchange, BASE_CONTEXT);
        if (segments == null) {
            return;
        }
        if (segments.length == 0) {
            List<BureauCashflowDetails> list = bureauService.getAllBureauCashflowDetails();
            HttpUtil.sendSuccess(exchange, 200, "Bureau and cashflow details retrieved successfully", list);
            return;
        }
        if (segments.length == 1) {
            long id = HttpUtil.parsePositiveId(segments[0], "bureauId");
            BureauCashflowDetails details = bureauService.getBureauCashflowById(id);
            if (details == null) {
                sendNotFound(exchange, "Bureau and cashflow details with ID " + id + " not found.");
                return;
            }
            HttpUtil.sendSuccess(exchange, 200, "Bureau and cashflow details retrieved successfully", details);
            return;
        }
        if (segments.length == 2 && "application".equals(segments[0])) {
            long applicationId = HttpUtil.parsePositiveId(segments[1], "applicationId");
            BureauCashflowDetails details = bureauService.getBureauCashflowByApplicationId(applicationId);
            if (details == null) {
                sendNotFound(exchange, "Bureau and cashflow details for application ID " + applicationId + " not found.");
                return;
            }
            HttpUtil.sendSuccess(exchange, 200, "Bureau and cashflow details retrieved successfully", details);
            return;
        }
        sendNotFound(exchange, "Unknown path under /api/bureau-cashflow.");
    }

    @Override
    protected void doPost(HttpExchange exchange) throws Exception {
        String[] segments = requireValidPath(exchange, BASE_CONTEXT);
        if (segments == null) {
            return;
        }
        if (segments.length != 0) {
            sendNotFound(exchange, "POST is only supported on /api/bureau-cashflow.");
            return;
        }
        Map<String, Object> body = readJsonBody(exchange);
        BureauCashflowDetails details = fromMap(body);
        long id = bureauService.addBureauCashflowDetails(details);
        BureauCashflowDetails created = bureauService.getBureauCashflowById(id);
        HttpUtil.sendSuccess(exchange, 201, "Bureau and cashflow details created successfully",
                created != null ? created : details);
    }

    @Override
    protected void doPut(HttpExchange exchange) throws Exception {
        String[] segments = requireValidPath(exchange, BASE_CONTEXT);
        if (segments == null) {
            return;
        }
        if (segments.length != 1) {
            sendNotFound(exchange, "PUT requires /api/bureau-cashflow/{id}.");
            return;
        }
        long id = HttpUtil.parsePositiveId(segments[0], "bureauId");
        Map<String, Object> body = readJsonBody(exchange);
        BureauCashflowDetails details = fromMap(body);
        details.setBureauId(id);
        boolean updated = bureauService.updateBureauCashflowDetails(details);
        if (!updated) {
            sendNotFound(exchange, "Bureau and cashflow details with ID " + id + " not found.");
            return;
        }
        BureauCashflowDetails refreshed = bureauService.getBureauCashflowById(id);
        HttpUtil.sendSuccess(exchange, 200, "Bureau and cashflow details updated successfully",
                refreshed != null ? refreshed : details);
    }

    @Override
    protected void doDelete(HttpExchange exchange) throws Exception {
        String[] segments = requireValidPath(exchange, BASE_CONTEXT);
        if (segments == null) {
            return;
        }
        if (segments.length != 1) {
            sendNotFound(exchange, "DELETE requires /api/bureau-cashflow/{id}.");
            return;
        }
        long id = HttpUtil.parsePositiveId(segments[0], "bureauId");
        boolean deleted = bureauService.deleteBureauCashflowDetails(id);
        if (!deleted) {
            sendNotFound(exchange, "Bureau and cashflow details with ID " + id + " not found.");
            return;
        }
        sendDeleted(exchange, "Bureau and cashflow details", id);
    }

    private BureauCashflowDetails fromMap(Map<String, Object> map) {
        BureauCashflowDetails d = new BureauCashflowDetails();
        d.setApplicationId(JsonUtil.requireLong(map, "applicationId"));
        d.setCreditScore(JsonUtil.requireInt(map, "creditScore"));
        d.setCreditInquiries6m(intOrZero(map, "creditInquiries6m"));
        d.setMaxDpd12m(intOrZero(map, "maxDpd12m"));
        d.setMaxDpd24m(intOrZero(map, "maxDpd24m"));
        d.setCreditCardLimit(decimalOrZero(map, "creditCardLimit"));
        d.setCreditCardOutstanding(decimalOrZero(map, "creditCardOutstanding"));
        d.setAverageBankBalance(decimalOrZero(map, "averageBankBalance"));
        d.setEmiBounces6m(intOrZero(map, "emiBounces6m"));
        d.setSavingsBalance(decimalOrZero(map, "savingsBalance"));
        d.setMutualFunds(decimalOrZero(map, "mutualFunds"));
        d.setFixedDeposits(decimalOrZero(map, "fixedDeposits"));
        return d;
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
