package com.bootcamp.technology.domain.port.api;

import com.bootcamp.technology.domain.model.Technology;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IGetTechnologyServicePort {
    Mono<Technology> getTechnologyById(Long id);
    Flux<Technology> getTechnologiesByIds(List<Long> ids);
}
