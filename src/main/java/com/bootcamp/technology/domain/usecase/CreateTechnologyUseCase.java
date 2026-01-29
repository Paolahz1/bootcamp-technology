package com.bootcamp.technology.domain.usecase;

import com.bootcamp.technology.domain.exception.InvalidTechnologyException;
import com.bootcamp.technology.domain.exception.TechnologyAlreadyExistsException;
import com.bootcamp.technology.domain.model.Technology;
import com.bootcamp.technology.domain.port.api.ICreateTechnologyServicePort;
import com.bootcamp.technology.domain.port.spi.ITechnologyPersistencePort;
import reactor.core.publisher.Mono;

public class CreateTechnologyUseCase implements ICreateTechnologyServicePort {
    private final ITechnologyPersistencePort persistencePort;
    
    private static final int MAX_NAME_LENGTH = 50;
    private static final int MAX_DESCRIPTION_LENGTH = 90;
    
    public CreateTechnologyUseCase(ITechnologyPersistencePort persistencePort) {
        this.persistencePort = persistencePort;
    }
    
    @Override
    public Mono<Technology> createTechnology(Technology technology) {
        return validateTechnology(technology)
        // 1. Obtenemos si existe o no (Mono<Boolean>)
        // Usamos defer para evaluar después de que la validación complete
        .then(Mono.defer(() -> persistencePort.existsByName(technology.getName())))
        
        // 2. FILTRO: "Solo pasa si NO existe (!exists)"
        // Si exists es true, el filtro lo detiene y devuelve un Mono.empty()
        .filter(exists -> !exists)
        
        // 3. REACCIÓN AL VACÍO: "¿No pasó nada por el filtro?"
        // Significa que existía. Lanzamos el error aquí.
        .switchIfEmpty(Mono.error(new TechnologyAlreadyExistsException(technology.getName())))
        
        // 4. ACCIÓN FINAL: Si llegamos aquí, es que pasó el filtro (no existía).
        // Ignoramos el booleano 'false' que traemos y guardamos la tecnología.
        .flatMap(allowed -> persistencePort.save(technology));
    }
    
    private Mono<Void> validateTechnology(Technology technology) {
        if (technology.getName() == null || technology.getName().isBlank()) {
            return Mono.error(new InvalidTechnologyException("El nombre es obligatorio"));
        }
        if (technology.getDescription() == null || technology.getDescription().isBlank()) {
            return Mono.error(new InvalidTechnologyException("La descripción es obligatoria"));
        }
        if (technology.getName().length() > MAX_NAME_LENGTH) {
            return Mono.error(new InvalidTechnologyException("El nombre no puede exceder " + MAX_NAME_LENGTH + " caracteres"));
        }
        if (technology.getDescription().length() > MAX_DESCRIPTION_LENGTH) {
            return Mono.error(new InvalidTechnologyException("La descripción no puede exceder " + MAX_DESCRIPTION_LENGTH + " caracteres"));
        }
        return Mono.empty();
    }
}
