package com.bootcamp.technology.infrastructure.output.mysql.repository;

import com.bootcamp.technology.infrastructure.output.mysql.entity.TechnologyEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface ITechnologyRepository extends ReactiveCrudRepository<TechnologyEntity, Long> {
    
    Mono<Boolean> existsByName(String name);
    
    Flux<TechnologyEntity> findByIdIn(List<Long> ids);
}
