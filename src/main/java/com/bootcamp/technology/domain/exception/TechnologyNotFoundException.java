package com.bootcamp.technology.domain.exception;

public class TechnologyNotFoundException extends RuntimeException {
    public TechnologyNotFoundException(Long id) {
        super("Tecnología con ID " + id + " no encontrada");
    }
}
