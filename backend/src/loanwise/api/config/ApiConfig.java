package loanwise.api.config;

/**
 * Central configuration constants for the LoanWise HTTP API server.
 */
public final class ApiConfig {
    public static final String HOST = "localhost";
    public static final int PORT = 8080;
    public static final String BASE_PATH = "/api";
    public static final String BASE_URL = "http://" + HOST + ":" + PORT + BASE_PATH;

    public static final int BACKLOG = 50;
    public static final int THREAD_POOL_SIZE = 8;
    public static final int SHUTDOWN_DELAY_SECONDS = 2;
    public static final int MAX_REQUEST_BODY_BYTES = 1024 * 1024; // 1 MB

    public static final String CONTENT_TYPE_JSON = "application/json; charset=UTF-8";
    public static final String CORS_ALLOW_ORIGIN = "*";
    public static final String CORS_ALLOW_METHODS = "GET, POST, PUT, DELETE, OPTIONS";
    public static final String CORS_ALLOW_HEADERS = "Content-Type, Accept";
    public static final String CORS_MAX_AGE = "3600";

    private ApiConfig() {
    }
}
