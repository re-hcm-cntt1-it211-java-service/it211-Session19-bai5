package com.example.bt5.exception;

public class RevokedRefreshTokenException extends RuntimeException {
    public RevokedRefreshTokenException(String message) {
        super(message);
    }
}
