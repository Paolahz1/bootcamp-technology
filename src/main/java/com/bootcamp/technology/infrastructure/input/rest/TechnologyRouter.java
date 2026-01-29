package com.bootcamp.technology.infrastructure.input.rest;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

@Configuration
public class TechnologyRouter {

    @Bean
    public RouterFunction<ServerResponse> technologyRoutes(TechnologyHandler handler) {
        return RouterFunctions.route()
                .path("/api/technologies", builder -> builder
                        .POST("", handler::createTechnology)
                        .GET("/{id}", handler::getTechnologyById)
                        .GET("/by-ids", handler::getTechnologiesByIds)
                )
                .build();
    }
}
