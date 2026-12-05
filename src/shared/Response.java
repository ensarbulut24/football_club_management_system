package shared;

/**
 * Standardized response object to communicate results 
 * between the Application Layer and Presentation Layer.
 */
public class Response {
    private boolean success;
    private String message;
    private Object data;

    public Response(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public Response(boolean success, String message, Object data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public Object getData() {
        return data;
    }
}
