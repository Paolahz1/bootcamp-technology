package com.bootcamp.technology.infrastructure.input.rest;

import com.bootcamp.technology.application.dto.CreateTechnologyRequest;
import com.bootcamp.technology.application.service.TechnologyApplicationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Component
public class TechnologyHandler {
    private final TechnologyApplicationService applicationService;

    public TechnologyHandler(TechnologyApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    public Mono<ServerResponse> createTechnology(ServerRequest request) {
        return request.bodyToMono(CreateTechnologyRequest.class)
                .flatMap(applicationService::createTechnology)
                .flatMap(response -> ServerResponse.status(HttpStatus.CREATED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(response));
    }

    public Mono<ServerResponse> getTechnologyById(ServerRequest request) {
        return Mono.just(request.pathVariable("id"))
            .map(Long::parseLong) 
            .flatMap(id -> applicationService.getTechnologyById(id))
            .flatMap(response -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(response))
           .onErrorResume(NumberFormatException.class, e -> ServerResponse.badRequest().build());
    }

    public Mono<ServerResponse> getTechnologiesByIds(ServerRequest request) {
       return Mono.justOrEmpty(request.queryParam("ids"))
                .map(s -> Arrays.stream(s.split(","))
                        .map(String::trim)    // Quitamos espacios por si envían "1, 2"
                        .map(Long::parseLong)
                        .toList())
                .defaultIfEmpty(Collections.emptyList())
                .flatMap(ids -> applicationService.getTechnologiesByIds(ids) // Aquí es un FLUX<Technology> (Muchos)
                    .collectList()) // Recolectamos resultados del servicio
                .flatMap(response -> ServerResponse.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(response))
                .onErrorResume(NumberFormatException.class, e -> ServerResponse.badRequest().build());

    }
}
