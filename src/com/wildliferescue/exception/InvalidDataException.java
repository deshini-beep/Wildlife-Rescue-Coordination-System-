package com.wildliferescue.exception;


public class InvalidDataException extends RescueSystemException {

    public InvalidDataException(String message) {
        super(message);
    }

    public InvalidDataException(String message, Throwable cause) {
        super(message, cause);
    }
}