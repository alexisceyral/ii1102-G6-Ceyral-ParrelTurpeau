package org.example;

public class ErreurApi extends RuntimeException {
    public ErreurApi(String message) {
        super(message);
    }

    public ErreurApi(String message, Throwable cause) {
        super(message, cause);
    }
}
