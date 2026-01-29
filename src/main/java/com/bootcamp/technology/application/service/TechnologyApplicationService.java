package com.bootcamp.technology.application.service;

import com.bootcamp.technology.application.dto.CreateTechnologyRequest;
import com.bootcamp.technology.application.dto.TechnologyResponse;
import com.bootcamp.technology.application.mapper.ITechnologyApplicationMapper;
import com.bootcamp.technology.domain.port.api.ICreateTechnologyServicePort;
import com.bootcamp.technology.domain.port.api.IGetTechnologyServicePort;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class TechnologyApplicationService {
    private final ICreateTechnologyServicePort createPort;
    private final IGetTechnologyServicePort getPort;
    private final ITechnologyApplicationMapper mapper;

    public TechnologyApplicationService(
            ICreateTechnologyServicePort createPort,
            IGetTechnologyServicePort getPort,
            ITechnologyApplicationMapper mapper) {
        this.createPort = createPort;
        this.getPort = getPort;
        this.mapper = mapper;
    }

    public Mono<TechnologyResponse> createTechnology(CreateTechnologyRequest request) {
        return createPort.createTechnology(mapper.toDomain(request))
                .map(mapper::toResponse);
    }

    public Mono<TechnologyResponse> getTechnologyById(Long id) {
        return getPort.getTechnologyById(id)
                .map(mapper::toResponse);
    }

    public Flux<TechnologyResponse> getTechnologiesByIds(List<Long> ids) {
        return getPort.getTechnologiesByIds(ids)
                .map(mapper::toResponse);
    }
}
