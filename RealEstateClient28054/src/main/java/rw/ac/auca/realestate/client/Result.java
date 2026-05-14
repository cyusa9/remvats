package rw.ac.auca.realestate.client;

/**
 * A generic container for service/controller results.
 * Decouples the logic from the UI by carrying either data or an error message.
 */
public class Result<T> {
    private final T data;
    private final String error;
    private final boolean success;

    private Result(T data, String error, boolean success) {
        this.data = data;
        this.error = error;
        this.success = success;
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(data, null, true);
    }

    public static <T> Result<T> failure(String message) {
        return new Result<>(null, message, false);
    }

    public boolean isSuccess() { return success; }
    public T getData() { return data; }
    public String getError() { return error; }
    
    public boolean isFailure() { return !success; }
}
