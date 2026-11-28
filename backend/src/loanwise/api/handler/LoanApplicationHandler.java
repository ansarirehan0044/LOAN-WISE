package loanwise.api.handler;

import com.sun.net.httpserver.HttpExchange;
import loanwise.api.config.ApiConfig;
import loanwise.api.util.HttpUtil;
import loanwise.api.util.JsonUtil;
import loanwise.model.LoanApplication;
import loanwise.service.LoanApplicationService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * REST handler for /api/loan-applications endpoints.
 */
public class LoanApplicationHandler extends BaseApiHandler {
    private static final String BASE_CONTEXT = ApiConfig.BASE_PATH + "/loan-applications";
    private final LoanApplicationService loanApplicationService = new LoanApplicationService();

    @Override
    protected void doGet(HttpExchange exchange) throws Exception {
        String[] segments = requireValidPath(exchange, BASE_CONTEXT);
        if (segments == null) {
            return;
        }
        if (segments.length == 0) {
            List<LoanApplication> applications = loanApplicationService.getAllLoanApplications();
            HttpUtil.sendSuccess(exchange, 200, "Loan applications retrieved successfully", applications);
            return;
        }
        if (segments.length == 1) {
            long id = HttpUtil.parsePositiveId(segments[0], "applicationId");
            LoanApplication app = loanApplicationService.getLoanApplicationById(id);
            if (app == null) {
                sendNotFound(exchange, "Loan application with ID " + id + " not found.");
                return;
            }
            HttpUtil.sendSuccess(exchange, 200, "Loan application retrieved successfully", app);
            return;
        }
        if (segments.length == 2 && "applicant".equals(segments[0])) {
            long applicantId = HttpUtil.parsePositiveId(segments[1], "applicantId");
            List<LoanApplication> apps = loanApplicationService.getLoanApplicationsByApplicantId(applicantId);
            HttpUtil.sendSuccess(exchange, 200, "Applicant loan applications retrieved successfully", apps);
            return;
        }
        sendNotFound(exchange, "Unknown path under /api/loan-applications.");
    }

    @Override
    protected void doPost(HttpExchange exchange) throws Exception {
        String[] segments = requireValidPath(exchange, BASE_CONTEXT);
        if (segments == null) {
            return;
        }
        if (segments.length != 0) {
            sendNotFound(exchange, "POST is only supported on /api/loan-applications.");
            return;
        }
        Map<String, Object> body = readJsonBody(exchange);
        LoanApplication app = fromMap(body);
        long id = loanApplicationService.addLoanApplication(app);
        LoanApplication created = loanApplicationService.getLoanApplicationById(id);
        HttpUtil.sendSuccess(exchange, 201, "Loan application created successfully",
                created != null ? created : app);
    }

    @Override
    protected void doPut(HttpExchange exchange) throws Exception {
        String[] segments = requireValidPath(exchange, BASE_CONTEXT);
        if (segments == null) {
            return;
        }
        if (segments.length != 1) {
            sendNotFound(exchange, "PUT requires /api/loan-applications/{id}.");
            return;
        }
        long id = HttpUtil.parsePositiveId(segments[0], "applicationId");
        Map<String, Object> body = readJsonBody(exchange);
        LoanApplication app = fromMap(body);
        app.setApplicationId(id);
        boolean updated = loanApplicationService.updateLoanApplication(app);
        if (!updated) {
            sendNotFound(exchange, "Loan application with ID " + id + " not found.");
            return;
        }
        LoanApplication refreshed = loanApplicationService.getLoanApplicationById(id);
        HttpUtil.sendSuccess(exchange, 200, "Loan application updated successfully",
                refreshed != null ? refreshed : app);
    }

    @Override
    protected void doDelete(HttpExchange exchange) throws Exception {
        String[] segments = requireValidPath(exchange, BASE_CONTEXT);
        if (segments == null) {
            return;
        }
        if (segments.length != 1) {
            sendNotFound(exchange, "DELETE requires /api/loan-applications/{id}.");
            return;
        }
        long id = HttpUtil.parsePositiveId(segments[0], "applicationId");
        boolean deleted = loanApplicationService.deleteLoanApplication(id);
        if (!deleted) {
            sendNotFound(exchange, "Loan application with ID " + id + " not found.");
            return;
        }
        sendDeleted(exchange, "Loan application", id);
    }

    private LoanApplication fromMap(Map<String, Object> map) {
        LoanApplication app = new LoanApplication();
        app.setApplicantId(JsonUtil.requireLong(map, "applicantId"));
        if (map.containsKey("loanType")) {
            app.setLoanType(JsonUtil.getString(map, "loanType"));
        }
        app.setLoanAmount(JsonUtil.getBigDecimal(map, "loanAmount"));
        app.setTenureYears(JsonUtil.getBigDecimal(map, "tenureYears"));
        app.setInterestRate(JsonUtil.getBigDecimal(map, "interestRate"));
        if (map.containsKey("collateralType")) {
            app.setCollateralType(JsonUtil.getString(map, "collateralType"));
        }
        BigDecimal collateralValue = JsonUtil.getBigDecimal(map, "collateralValue");
        if (collateralValue != null) {
            app.setCollateralValue(collateralValue);
        }
        app.setApplicationDate(JsonUtil.getDateTime(map, "applicationDate"));
        if (map.containsKey("applicationStatus")) {
            app.setApplicationStatus(JsonUtil.getString(map, "applicationStatus"));
        }
        return app;
    }
}
