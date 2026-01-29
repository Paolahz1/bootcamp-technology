package com.bootcamp.technology.domain.port.spi;

import com.bootcamp.technology.domain.model.Technology;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface ITechnologyPersistencePort {
    Mono<Technology> save(Technology technology);
    Mono<Technology> findById(Long id);
    Flux<Technology> findByIdIn(List<Long> ids);
    Mono<Boolean> existsByName(String name);
}
