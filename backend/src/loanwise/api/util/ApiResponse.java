package loanwise.api.util;

/**
 * Standard JSON envelope returned by all LoanWise API endpoints.
 */
public class ApiResponse {
    private boolean success;
    private String message;
    private Object data;
    private Object error;

    public ApiResponse() {
    }

    public ApiResponse(boolean success, String message, Object data, Object error) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.error = error;
    }

    public static ApiResponse ok(String message, Object data) {
        return new ApiResponse(true, message, data, null);
    }

    public static ApiResponse error(String message, Object error) {
        return new ApiResponse(false, message, null, error);
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public Object getError() {
        return error;
    }

    public void setError(Object error) {
        this.error = error;
    }
}
