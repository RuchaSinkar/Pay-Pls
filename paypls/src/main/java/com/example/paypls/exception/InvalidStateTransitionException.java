package com.example.paypls.exception;

public class InvalidStateTransitionException extends Throwable {
    public InvalidStateTransitionException(String message) {
        super(message);
    }
}
