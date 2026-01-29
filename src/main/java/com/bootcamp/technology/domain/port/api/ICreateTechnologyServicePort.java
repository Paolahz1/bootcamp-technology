package com.bootcamp.technology.domain.port.api;

import com.bootcamp.technology.domain.model.Technology;
import reactor.core.publisher.Mono;

public interface ICreateTechnologyServicePort {
    Mono<Technology> createTechnology(Technology technology);
}
