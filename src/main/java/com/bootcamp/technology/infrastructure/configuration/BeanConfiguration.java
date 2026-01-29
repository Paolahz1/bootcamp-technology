package com.bootcamp.technology.infrastructure.configuration;

import com.bootcamp.technology.domain.port.api.ICreateTechnologyServicePort;
import com.bootcamp.technology.domain.port.api.IGetTechnologyServicePort;
import com.bootcamp.technology.domain.port.spi.ITechnologyPersistencePort;
import com.bootcamp.technology.domain.usecase.CreateTechnologyUseCase;
import com.bootcamp.technology.domain.usecase.GetTechnologyUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {
    
    @Bean
    public ICreateTechnologyServicePort createTechnologyServicePort(ITechnologyPersistencePort persistencePort) {
        return new CreateTechnologyUseCase(persistencePort);
    }
    
    @Bean
    public IGetTechnologyServicePort getTechnologyServicePort(ITechnologyPersistencePort persistencePort) {
        return new GetTechnologyUseCase(persistencePort);
    }
}
