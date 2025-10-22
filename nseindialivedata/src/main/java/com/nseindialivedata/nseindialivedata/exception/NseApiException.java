package com.nseindialivedata.nseindialivedata.exception;

public class NseApiException extends RuntimeException {
    public NseApiException(String message) {
        super(message);
    }

    public NseApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
