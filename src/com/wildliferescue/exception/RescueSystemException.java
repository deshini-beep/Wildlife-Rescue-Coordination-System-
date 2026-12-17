package com.wildliferescue.exception;


public class RescueSystemException extends RuntimeException {


    public RescueSystemException(String message) {
        super(message);
    }

    public RescueSystemException(String message, Throwable cause) {
        super(message, cause);
    }
}