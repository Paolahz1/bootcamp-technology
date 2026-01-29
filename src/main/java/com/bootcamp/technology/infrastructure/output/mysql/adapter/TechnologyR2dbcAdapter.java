package com.bootcamp.technology.infrastructure.output.mysql.adapter;

import com.bootcamp.technology.domain.model.Technology;
import com.bootcamp.technology.domain.port.spi.ITechnologyPersistencePort;
import com.bootcamp.technology.infrastructure.output.mysql.mapper.ITechnologyEntityMapper;
import com.bootcamp.technology.infrastructure.output.mysql.repository.ITechnologyRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
public class TechnologyR2dbcAdapter implements ITechnologyPersistencePort {
    
    private final ITechnologyRepository repository;
    private final ITechnologyEntityMapper mapper;

    public TechnologyR2dbcAdapter(ITechnologyRepository repository, ITechnologyEntityMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Mono<Technology> save(Technology technology) {
        return repository.save(mapper.toEntity(technology))
                .map(mapper::toDomain);
    }

    @Override
    public Mono<Technology> findById(Long id) {
        return repository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public Flux<Technology> findByIdIn(List<Long> ids) {
        return repository.findByIdIn(ids)
                .map(mapper::toDomain);
    }

    @Override
    public Mono<Boolean> existsByName(String name) {
        return repository.existsByName(name);
    }
}
