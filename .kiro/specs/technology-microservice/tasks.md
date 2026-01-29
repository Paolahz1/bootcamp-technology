# Plan de Implementación: Microservicio de Tecnología

## Visión General

Este plan detalla las tareas para implementar el microservicio de Tecnología usando Spring WebFlux, arquitectura hexagonal y R2DBC para MySQL.

## Tareas

- [x] 1. Configurar proyecto y dependencias
  - Actualizar build.gradle con dependencias de WebFlux, R2DBC MySQL, MapStruct, Swagger
  - Configurar application.yml con puerto 8081 y conexión R2DBC
  - Crear script SQL para la tabla technology
  - _Requisitos: 5.5, 6.3_

- [x] 2. Implementar capa de dominio
  - [x] 2.1 Crear modelo Technology
    - Crear clase Technology con id, name, description
    - Sin anotaciones de frameworks
    - _Requisitos: 4.1_
  
  - [x] 2.2 Crear excepciones de dominio
    - TechnologyAlreadyExistsException
    - TechnologyNotFoundException
    - InvalidTechnologyException
    - _Requisitos: 7.1, 7.2, 7.3_
  
  - [x] 2.3 Crear puertos
    - ICreateTechnologyServicePort con Mono<Technology>
    - IGetTechnologyServicePort con Mono<Technology> y Flux<Technology>
    - ITechnologyPersistencePort con métodos reactivos
    - _Requisitos: 4.2, 4.3, 5.1, 5.2_
  
  - [x] 2.4 Implementar CreateTechnologyUseCase
    - Validaciones de nombre y descripción
    - Verificación de unicidad
    - Retornar Mono<Technology>
    - _Requisitos: 1.1, 1.2, 1.3, 1.4, 1.5, 1.6, 4.6_
  
  - [x] 2.5 Implementar GetTechnologyUseCase
    - getTechnologyById con switchIfEmpty para 404
    - getTechnologiesByIds retornando Flux
    - _Requisitos: 2.1, 2.2, 3.1, 3.2_

- [ ] 3. Implementar capa de aplicación
  - [x] 3.1 Crear DTOs
    - CreateTechnologyRequest (record)
    - TechnologyResponse (record)
    - _Requisitos: 1.1_
  
  - [x] 3.2 Crear ITechnologyApplicationMapper
    - Mapper con MapStruct
    - toDomain y toResponse
    - _Requisitos: 1.1_
  
  - [x] 3.3 Implementar TechnologyApplicationService
    - Inyectar puertos y mapper
    - Métodos reactivos que transforman DTOs
    - _Requisitos: 1.1, 2.1, 3.1_

- [ ] 4. Implementar capa de infraestructura - Output
  - [x] 4.1 Crear TechnologyEntity
    - Anotaciones @Table, @Id de R2DBC
    - _Requisitos: 5.5_
  
  - [x] 4.2 Crear ITechnologyRepository
    - Extender ReactiveCrudRepository
    - existsByName, findByIdIn
    - _Requisitos: 5.5, 6.3_
  
  - [x] 4.3 Crear ITechnologyEntityMapper
    - Mapper con MapStruct
    - toEntity y toDomain
    - _Requisitos: 5.5_
  
  - [x] 4.4 Implementar TechnologyR2dbcAdapter
    - Implementar ITechnologyPersistencePort
    - Usar repositorio y mapper
    - _Requisitos: 4.5, 5.5_

- [ ] 5. Implementar capa de infraestructura - Input
  - [x] 5.1 Crear TechnologyHandler
    - Métodos que retornan Mono<ServerResponse>
    - Parsear request body y path variables
    - _Requisitos: 4.4, 5.4, 6.1, 6.2_
  
  - [x] 5.2 Crear TechnologyRouter
    - RouterFunction con POST y GET
    - Rutas: /api/technologies, /{id}, /by-ids
    - _Requisitos: 4.4, 5.4_

- [x] 6. Implementar configuración y manejo de errores
  - [x] 6.1 Crear BeanConfiguration
    - Beans para casos de uso
    - _Requisitos: 4.2, 4.3_
  
  - [x] 6.2 Crear GlobalExceptionHandler
    - Implementar WebExceptionHandler
    - Mapear excepciones a códigos HTTP
    - _Requisitos: 7.1, 7.2, 7.3, 7.4_

- [x] 7. Checkpoint - Verificar compilación
  - Asegurar que el proyecto compila sin errores
  - Preguntar al usuario si hay dudas

- [x] 8. Implementar tests unitarios
  - [x] 8.1 CreateTechnologyUseCaseTest
    - Test crear exitosamente
    - Test error nombre duplicado
    - Test validaciones (nombre vacío, descripción vacía, límites)
    - _Requisitos: 1.1, 1.2, 1.3, 1.4, 1.5, 1.6_
  
  - [x] 8.2 GetTechnologyUseCaseTest
    - Test obtener por ID existente
    - Test error ID no encontrado
    - Test obtener por múltiples IDs
    - _Requisitos: 2.1, 2.2, 3.1, 3.2_

- [ ] 9. Implementar tests de integración
  - [ ] 9.1 TechnologyRouterIntegrationTest
    - Configurar Testcontainers MySQL
    - Test POST crear tecnología
    - Test POST error nombre duplicado
    - Test GET por ID existente
    - Test GET por ID no encontrado
    - Test GET por múltiples IDs
    - _Requisitos: 1.1, 1.2, 2.1, 2.2, 3.1, 3.2_

- [ ] 10. Checkpoint final
  - Asegurar que todos los tests pasan
  - Preguntar al usuario si hay dudas

## Notas

- Las tareas marcadas con `*` son opcionales (tests)
- Cada tarea referencia los requisitos específicos que implementa
- El proyecto usa Java 17+ con Spring Boot 3.2
