package com.bootcamp.technology.domain.exception;

public class InvalidTechnologyException extends RuntimeException {
    public InvalidTechnologyException(String message) {
        super(message);
    }
}
