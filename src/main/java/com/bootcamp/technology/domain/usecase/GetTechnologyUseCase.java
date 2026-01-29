package com.bootcamp.technology.domain.usecase;

import com.bootcamp.technology.domain.exception.TechnologyNotFoundException;
import com.bootcamp.technology.domain.model.Technology;
import com.bootcamp.technology.domain.port.api.IGetTechnologyServicePort;
import com.bootcamp.technology.domain.port.spi.ITechnologyPersistencePort;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public class GetTechnologyUseCase implements IGetTechnologyServicePort {
    
    private final ITechnologyPersistencePort persistencePort;
    
    public GetTechnologyUseCase(ITechnologyPersistencePort persistencePort) {
        this.persistencePort = persistencePort;
    }
    
    @Override
    public Mono<Technology> getTechnologyById(Long id) {
        return persistencePort.findById(id)
            .switchIfEmpty(Mono.error(new TechnologyNotFoundException(id)));
    }
    
    @Override
    public Flux<Technology> getTechnologiesByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Flux.empty();
        }
        return persistencePort.findByIdIn(ids);
    }
}
