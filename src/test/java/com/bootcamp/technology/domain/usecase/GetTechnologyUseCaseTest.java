package com.bootcamp.technology.domain.usecase;

import com.bootcamp.technology.domain.exception.TechnologyNotFoundException;
import com.bootcamp.technology.domain.model.Technology;
import com.bootcamp.technology.domain.port.spi.ITechnologyPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetTechnologyUseCaseTest {

    @Mock
    private ITechnologyPersistencePort persistencePort;

    private GetTechnologyUseCase getTechnologyUseCase;

    @BeforeEach
    void setUp() {
        getTechnologyUseCase = new GetTechnologyUseCase(persistencePort);
    }

    @Test
    void shouldGetTechnologyByIdSuccessfully() {
        // Given
        Long id = 1L;
        Technology technology = new Technology(id, "Java", "Programming language");

        when(persistencePort.findById(id)).thenReturn(Mono.just(technology));

        // When & Then
        StepVerifier.create(getTechnologyUseCase.getTechnologyById(id))
                .expectNext(technology)
                .verifyComplete();
    }

    @Test
    void shouldThrowExceptionWhenTechnologyNotFound() {
        // Given
        Long id = 999L;

        when(persistencePort.findById(id)).thenReturn(Mono.empty());

        // When & Then
        StepVerifier.create(getTechnologyUseCase.getTechnologyById(id))
                .expectErrorMatches(throwable -> 
                    throwable instanceof TechnologyNotFoundException &&
                    throwable.getMessage().contains("999"))
                .verify();
    }

    @Test
    void shouldGetMultipleTechnologiesByIds() {
        // Given
        List<Long> ids = Arrays.asList(1L, 2L, 3L);
        Technology tech1 = new Technology(1L, "Java", "Programming language");
        Technology tech2 = new Technology(2L, "Python", "Scripting language");
        Technology tech3 = new Technology(3L, "JavaScript", "Web language");

        when(persistencePort.findByIdIn(ids)).thenReturn(Flux.just(tech1, tech2, tech3));

        // When & Then
        StepVerifier.create(getTechnologyUseCase.getTechnologiesByIds(ids))
                .expectNext(tech1)
                .expectNext(tech2)
                .expectNext(tech3)
                .verifyComplete();
    }

    @Test
    void shouldReturnEmptyFluxWhenIdsListIsEmpty() {
        // Given
        List<Long> emptyIds = Collections.emptyList();

        // When & Then
        StepVerifier.create(getTechnologyUseCase.getTechnologiesByIds(emptyIds))
                .verifyComplete();
    }

    @Test
    void shouldReturnEmptyFluxWhenIdsListIsNull() {
        // Given
        List<Long> nullIds = null;

        // When & Then
        StepVerifier.create(getTechnologyUseCase.getTechnologiesByIds(nullIds))
                .verifyComplete();
    }

    @Test
    void shouldReturnPartialResultsWhenSomeIdsNotFound() {
        // Given
        List<Long> ids = Arrays.asList(1L, 2L, 999L);
        Technology tech1 = new Technology(1L, "Java", "Programming language");
        Technology tech2 = new Technology(2L, "Python", "Scripting language");

        when(persistencePort.findByIdIn(ids)).thenReturn(Flux.just(tech1, tech2));

        // When & Then
        StepVerifier.create(getTechnologyUseCase.getTechnologiesByIds(ids))
                .expectNext(tech1)
                .expectNext(tech2)
                .verifyComplete();
    }

    @Test
    void shouldReturnEmptyFluxWhenNoTechnologiesFoundForIds() {
        // Given
        List<Long> ids = Arrays.asList(999L, 998L);

        when(persistencePort.findByIdIn(ids)).thenReturn(Flux.empty());

        // When & Then
        StepVerifier.create(getTechnologyUseCase.getTechnologiesByIds(ids))
                .verifyComplete();
    }

    @Test
    void shouldGetSingleTechnologyByIdsList() {
        // Given
        List<Long> ids = Collections.singletonList(1L);
        Technology technology = new Technology(1L, "Java", "Programming language");

        when(persistencePort.findByIdIn(ids)).thenReturn(Flux.just(technology));

        // When & Then
        StepVerifier.create(getTechnologyUseCase.getTechnologiesByIds(ids))
                .expectNext(technology)
                .verifyComplete();
    }
}
