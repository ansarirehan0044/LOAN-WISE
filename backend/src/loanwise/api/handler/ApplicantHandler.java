package loanwise.api.handler;

import com.sun.net.httpserver.HttpExchange;
import loanwise.api.config.ApiConfig;
import loanwise.api.util.HttpUtil;
import loanwise.api.util.JsonUtil;
import loanwise.model.Applicant;
import loanwise.service.ApplicantService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * REST handler for /api/applicants endpoints.
 */
public class ApplicantHandler extends BaseApiHandler {
    private static final String BASE_CONTEXT = ApiConfig.BASE_PATH + "/applicants";
    private final ApplicantService applicantService = new ApplicantService();

    @Override
    protected void doGet(HttpExchange exchange) throws Exception {
        String[] segments = requireValidPath(exchange, BASE_CONTEXT);
        if (segments == null) {
            return;
        }
        if (segments.length == 0) {
            List<Applicant> applicants = applicantService.getAllApplicants();
            HttpUtil.sendSuccess(exchange, 200, "Applicants retrieved successfully", applicants);
            return;
        }
        if (segments.length == 1) {
            long id = HttpUtil.parsePositiveId(segments[0], "applicantId");
            Applicant applicant = applicantService.getApplicantById(id);
            if (applicant == null) {
                sendNotFound(exchange, "Applicant with ID " + id + " not found.");
                return;
            }
            HttpUtil.sendSuccess(exchange, 200, "Applicant retrieved successfully", applicant);
            return;
        }
        sendNotFound(exchange, "Unknown path under /api/applicants.");
    }

    @Override
    protected void doPost(HttpExchange exchange) throws Exception {
        String[] segments = requireValidPath(exchange, BASE_CONTEXT);
        if (segments == null) {
            return;
        }
        if (segments.length != 0) {
            sendNotFound(exchange, "POST is only supported on /api/applicants.");
            return;
        }
        Map<String, Object> body = readJsonBody(exchange);
        Applicant applicant = fromMap(body);
        long id = applicantService.addApplicant(applicant);
        Applicant created = applicantService.getApplicantById(id);
        HttpUtil.sendSuccess(exchange, 201, "Applicant created successfully",
                created != null ? created : applicant);
    }

    @Override
    protected void doPut(HttpExchange exchange) throws Exception {
        String[] segments = requireValidPath(exchange, BASE_CONTEXT);
        if (segments == null) {
            return;
        }
        if (segments.length != 1) {
            sendNotFound(exchange, "PUT requires /api/applicants/{id}.");
            return;
        }
        long id = HttpUtil.parsePositiveId(segments[0], "applicantId");
        Map<String, Object> body = readJsonBody(exchange);
        Applicant applicant = fromMap(body);
        applicant.setApplicantId(id);
        boolean updated = applicantService.updateApplicant(applicant);
        if (!updated) {
            sendNotFound(exchange, "Applicant with ID " + id + " not found.");
            return;
        }
        Applicant refreshed = applicantService.getApplicantById(id);
        HttpUtil.sendSuccess(exchange, 200, "Applicant updated successfully",
                refreshed != null ? refreshed : applicant);
    }

    @Override
    protected void doDelete(HttpExchange exchange) throws Exception {
        String[] segments = requireValidPath(exchange, BASE_CONTEXT);
        if (segments == null) {
            return;
        }
        if (segments.length != 1) {
            sendNotFound(exchange, "DELETE requires /api/applicants/{id}.");
            return;
        }
        long id = HttpUtil.parsePositiveId(segments[0], "applicantId");
        boolean deleted = applicantService.deleteApplicant(id);
        if (!deleted) {
            sendNotFound(exchange, "Applicant with ID " + id + " not found.");
            return;
        }
        sendDeleted(exchange, "Applicant", id);
    }

    private Applicant fromMap(Map<String, Object> map) {
        Applicant applicant = new Applicant();
        applicant.setName(JsonUtil.getString(map, "name"));
        applicant.setAge(JsonUtil.requireInt(map, "age"));

        String city = JsonUtil.getString(map, "city");
        applicant.setCity(city != null ? city : "");

        if (map.containsKey("cityTier")) {
            applicant.setCityTier(JsonUtil.getString(map, "cityTier"));
        }
        if (map.containsKey("customerType")) {
            applicant.setCustomerType(JsonUtil.getString(map, "customerType"));
        }
        BigDecimal vintage = JsonUtil.getBigDecimal(map, "etbVintageYears");
        if (vintage != null) {
            applicant.setEtbVintageYears(vintage);
        }
        applicant.setEtbProducts(JsonUtil.getJsonText(map, "etbProducts"));
        return applicant;
    }
}
