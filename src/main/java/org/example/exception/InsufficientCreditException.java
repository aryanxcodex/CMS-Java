package org.example.exception;

public class InsufficientCreditException extends BusinessException {
    public InsufficientCreditException(String message) {
        super(message);
    }
}
