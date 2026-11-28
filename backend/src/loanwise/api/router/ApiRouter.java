package loanwise.api.router;

import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import loanwise.api.config.ApiConfig;
import loanwise.api.handler.ApplicantHandler;
import loanwise.api.handler.ApplicationHistoryHandler;
import loanwise.api.handler.BureauCashflowHandler;
import loanwise.api.handler.EmiCalculationHandler;
import loanwise.api.handler.EmploymentHandler;
import loanwise.api.handler.FinancialHandler;
import loanwise.api.handler.HealthCheckHandler;
import loanwise.api.handler.LoanApplicationHandler;
import loanwise.api.handler.UnderwritingHandler;
import loanwise.api.util.HttpUtil;

/**
 * Central route registration for the LoanWise HTTP server.
 */
public final class ApiRouter {
    private ApiRouter() {
    }

    public static void registerRoutes(HttpServer server) {
        registerRoute(server, "/health", new HealthCheckHandler());
        registerRoute(server, "/applicants", new ApplicantHandler());
        registerRoute(server, "/loan-applications", new LoanApplicationHandler());
        registerRoute(server, "/employment", new EmploymentHandler());
        registerRoute(server, "/financial", new FinancialHandler());
        registerRoute(server, "/bureau-cashflow", new BureauCashflowHandler());
        registerRoute(server, "/underwriting", new UnderwritingHandler());
        registerRoute(server, "/emi", new EmiCalculationHandler());
        registerRoute(server, "/application-history", new ApplicationHistoryHandler());

        // Fallback context for unmatched /api/* routes
        server.createContext(ApiConfig.BASE_PATH, exchange -> {
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                HttpUtil.handlePreflight(exchange);
                return;
            }
            HttpUtil.sendError(
                    exchange,
                    404,
                    "Endpoint not found",
                    "NOT_FOUND",
                    "No handler registered for path: " + exchange.getRequestURI().getPath()
            );
        });
    }

    public static void registerRoute(HttpServer server, String subPath, HttpHandler handler) {
        String fullPath = ApiConfig.BASE_PATH + subPath;
        server.createContext(fullPath, handler);
    }
}
