package com.bootcamp.technology.domain.usecase;

import com.bootcamp.technology.domain.exception.InvalidTechnologyException;
import com.bootcamp.technology.domain.exception.TechnologyAlreadyExistsException;
import com.bootcamp.technology.domain.model.Technology;
import com.bootcamp.technology.domain.port.spi.ITechnologyPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateTechnologyUseCaseTest {

    @Mock
    private ITechnologyPersistencePort persistencePort;

    private CreateTechnologyUseCase createTechnologyUseCase;

    @BeforeEach
    void setUp() {
        createTechnologyUseCase = new CreateTechnologyUseCase(persistencePort);
    }

    @Test
    void shouldCreateTechnologySuccessfully() {
        // Given
        Technology technology = new Technology(null, "Java", "Programming language");
        Technology savedTechnology = new Technology(1L, "Java", "Programming language");

        when(persistencePort.existsByName("Java")).thenReturn(Mono.just(false));
        when(persistencePort.save(any(Technology.class))).thenReturn(Mono.just(savedTechnology));

        // When & Then
        StepVerifier.create(createTechnologyUseCase.createTechnology(technology))
                .expectNext(savedTechnology)
                .verifyComplete();
    }

    @Test
    void shouldThrowExceptionWhenNameAlreadyExists() {
        // Given
        Technology technology = new Technology(null, "Java", "Programming language");

        when(persistencePort.existsByName("Java")).thenReturn(Mono.just(true));

        // When & Then
        StepVerifier.create(createTechnologyUseCase.createTechnology(technology))
                .expectErrorMatches(throwable -> 
                    throwable instanceof TechnologyAlreadyExistsException &&
                    throwable.getMessage().contains("Java"))
                .verify();
    }

    @Test
    void shouldThrowExceptionWhenNameIsNull() {
        // Given
        Technology technology = new Technology(null, null, "Programming language");

        // When & Then
        StepVerifier.create(createTechnologyUseCase.createTechnology(technology))
                .expectError(InvalidTechnologyException.class)
                .verify();
    }

    @Test
    void shouldThrowExceptionWhenNameIsEmpty() {
        // Given
        Technology technology = new Technology(null, "", "Programming language");

        // When & Then
        StepVerifier.create(createTechnologyUseCase.createTechnology(technology))
                .expectError(InvalidTechnologyException.class)
                .verify();
    }

    @Test
    void shouldThrowExceptionWhenNameIsBlank() {
        // Given
        Technology technology = new Technology(null, "   ", "Programming language");

        // When & Then
        StepVerifier.create(createTechnologyUseCase.createTechnology(technology))
                .expectError(InvalidTechnologyException.class)
                .verify();
    }

    @Test
    void shouldThrowExceptionWhenDescriptionIsNull() {
        // Given
        Technology technology = new Technology(null, "Java", null);

        // When & Then
        StepVerifier.create(createTechnologyUseCase.createTechnology(technology))
                .expectError(InvalidTechnologyException.class)
                .verify();
    }

    @Test
    void shouldThrowExceptionWhenDescriptionIsEmpty() {
        // Given
        Technology technology = new Technology(null, "Java", "");

        // When & Then
        StepVerifier.create(createTechnologyUseCase.createTechnology(technology))
                .expectError(InvalidTechnologyException.class)
                .verify();
    }

    @Test
    void shouldThrowExceptionWhenDescriptionIsBlank() {
        // Given
        Technology technology = new Technology(null, "Java", "   ");

        // When & Then
        StepVerifier.create(createTechnologyUseCase.createTechnology(technology))
                .expectError(InvalidTechnologyException.class)
                .verify();
    }

    @Test
    void shouldThrowExceptionWhenNameExceedsMaxLength() {
        // Given
        String longName = "a".repeat(51); // 51 characters, exceeds limit of 50
        Technology technology = new Technology(null, longName, "Programming language");

        // When & Then
        StepVerifier.create(createTechnologyUseCase.createTechnology(technology))
                .expectError(InvalidTechnologyException.class)
                .verify();
    }

    @Test
    void shouldThrowExceptionWhenDescriptionExceedsMaxLength() {
        // Given
        String longDescription = "a".repeat(91); // 91 characters, exceeds limit of 90
        Technology technology = new Technology(null, "Java", longDescription);

        // When & Then
        StepVerifier.create(createTechnologyUseCase.createTechnology(technology))
                .expectError(InvalidTechnologyException.class)
                .verify();
    }

    @Test
    void shouldCreateTechnologyWithMaxLengthName() {
        // Given
        String maxLengthName = "a".repeat(50); // Exactly 50 characters
        Technology technology = new Technology(null, maxLengthName, "Programming language");
        Technology savedTechnology = new Technology(1L, maxLengthName, "Programming language");

        when(persistencePort.existsByName(maxLengthName)).thenReturn(Mono.just(false));
        when(persistencePort.save(any(Technology.class))).thenReturn(Mono.just(savedTechnology));

        // When & Then
        StepVerifier.create(createTechnologyUseCase.createTechnology(technology))
                .expectNext(savedTechnology)
                .verifyComplete();
    }

    @Test
    void shouldCreateTechnologyWithMaxLengthDescription() {
        // Given
        String maxLengthDescription = "a".repeat(90); // Exactly 90 characters
        Technology technology = new Technology(null, "Java", maxLengthDescription);
        Technology savedTechnology = new Technology(1L, "Java", maxLengthDescription);

        when(persistencePort.existsByName("Java")).thenReturn(Mono.just(false));
        when(persistencePort.save(any(Technology.class))).thenReturn(Mono.just(savedTechnology));

        // When & Then
        StepVerifier.create(createTechnologyUseCase.createTechnology(technology))
                .expectNext(savedTechnology)
                .verifyComplete();
    }
}
