package com.bais.api.exception;

/**
 * Кидается, когда токен отсутствует или не распознан сервером.
 */
public class InvalidTokenException extends RuntimeException {
    public InvalidTokenException(String message) {
        super(message);
    }
}
