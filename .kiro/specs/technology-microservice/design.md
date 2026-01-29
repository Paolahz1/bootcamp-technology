# Documento de Diseño: Microservicio de Tecnología

## Visión General

Este documento describe el diseño técnico del microservicio de Tecnología para el sistema On-Class. El microservicio implementa una arquitectura hexagonal con Spring WebFlux, utilizando RouterFunctions para los endpoints REST y R2DBC para la persistencia reactiva en MySQL.

**Endpoints:**
- POST /api/technologies - Crear tecnología
- GET /api/technologies/{id} - Obtener tecnología por ID
- GET /api/technologies/by-ids - Obtener múltiples tecnologías por IDs

Este microservicio es consumido por el microservicio de Capacidad para obtener información de las tecnologías asociadas a cada capacidad.

## Arquitectura

El microservicio sigue el patrón de Arquitectura Hexagonal (Ports & Adapters):

```mermaid
graph TB
    subgraph "Infraestructura - Input"
        Router[TechnologyRouter]
        Handler[TechnologyHandler]
    end
    
    subgraph "Aplicación"
        AppService[TechnologyApplicationService]
        DTOs[DTOs]
        AppMapper[ITechnologyApplicationMapper]
    end
    
    subgraph "Dominio"
        Model[Technology]
        CreateUC[CreateTechnologyUseCase]
        GetUC[GetTechnologyUseCase]
        APIPort[ICreateTechnologyServicePort<br/>IGetTechnologyServicePort]
        SPIPort[ITechnologyPersistencePort]
        Exceptions[Domain Exceptions]
    end
    
    subgraph "Infraestructura - Output"
        Adapter[TechnologyR2dbcAdapter]
        Entity[TechnologyEntity]
        Repo[ITechnologyRepository]
        EntityMapper[ITechnologyEntityMapper]
    end
    
    subgraph "Base de Datos"
        MySQL[(MySQL)]
    end
    
    Router --> Handler
    Handler --> AppService
    AppService --> AppMapper
    AppService --> APIPort
    APIPort --> CreateUC
    APIPort --> GetUC
    CreateUC --> SPIPort
    GetUC --> SPIPort
    SPIPort --> Adapter
    Adapter --> EntityMapper
    Adapter --> Repo
    Repo --> MySQL
```

### Flujo de Datos - Crear Tecnología

```mermaid
sequenceDiagram
    participant Client
    participant Router
    participant Handler
    participant AppService
    participant UseCase
    participant Adapter
    participant Repository
    participant MySQL

    Client->>Router: POST /api/technologies
    Router->>Handler: route(request)
    Handler->>AppService: createTechnology(request)
    AppService->>UseCase: execute(technology)
    UseCase->>UseCase: validar campos
    UseCase->>Adapter: existsByName(name)
    Adapter->>Repository: existsByName(name)
    Repository->>MySQL: SELECT EXISTS
    MySQL-->>Repository: false
    Repository-->>Adapter: Mono<false>
    Adapter-->>UseCase: Mono<false>
    UseCase->>Adapter: save(technology)
    Adapter->>Repository: save(entity)
    Repository->>MySQL: INSERT
    MySQL-->>Repository: entity
    Repository-->>Adapter: Mono<entity>
    Adapter-->>UseCase: Mono<technology>
    UseCase-->>AppService: Mono<technology>
    AppService-->>Handler: Mono<response>
    Handler-->>Router: ServerResponse
    Router-->>Client: 201 Created
```

## Componentes e Interfaces

### Capa de Dominio

#### Modelo de Dominio

```java
// domain/model/Technology.java
public class Technology {
    private Long id;
    private String name;
    private String description;
    
    // Constructor, getters, setters
    // Sin anotaciones de frameworks
}
```

#### Puertos de Entrada (API)

```java
// domain/port/api/ICreateTechnologyServicePort.java
public interface ICreateTechnologyServicePort {
    Mono<Technology> createTechnology(Technology technology);
}

// domain/port/api/IGetTechnologyServicePort.java
public interface IGetTechnologyServicePort {
    Mono<Technology> getTechnologyById(Long id);
    Flux<Technology> getTechnologiesByIds(List<Long> ids);
}
```

#### Puerto de Salida (SPI)

```java
// domain/port/spi/ITechnologyPersistencePort.java
public interface ITechnologyPersistencePort {
    Mono<Technology> save(Technology technology);
    Mono<Technology> findById(Long id);
    Flux<Technology> findByIdIn(List<Long> ids);
    Mono<Boolean> existsByName(String name);
}
```

#### Excepciones de Dominio

```java
// domain/exception/TechnologyAlreadyExistsException.java
public class TechnologyAlreadyExistsException extends RuntimeException {
    public TechnologyAlreadyExistsException(String name) {
        super("La tecnología con nombre '" + name + "' ya existe");
    }
}

// domain/exception/TechnologyNotFoundException.java
public class TechnologyNotFoundException extends RuntimeException {
    public TechnologyNotFoundException(Long id) {
        super("Tecnología con ID " + id + " no encontrada");
    }
}

// domain/exception/InvalidTechnologyException.java
public class InvalidTechnologyException extends RuntimeException {
    public InvalidTechnologyException(String message) {
        super(message);
    }
}
```

#### Casos de Uso

```java
// domain/usecase/CreateTechnologyUseCase.java
public class CreateTechnologyUseCase implements ICreateTechnologyServicePort {
    private final ITechnologyPersistencePort persistencePort;
    
    private static final int MAX_NAME_LENGTH = 50;
    private static final int MAX_DESCRIPTION_LENGTH = 90;
    
    @Override
    public Mono<Technology> createTechnology(Technology technology) {
        return validateTechnology(technology)
            .then(persistencePort.existsByName(technology.getName()))
            .flatMap(exists -> {
                if (exists) {
                    return Mono.error(new TechnologyAlreadyExistsException(technology.getName()));
                }
                return persistencePort.save(technology);
            });
    }
    
    private Mono<Void> validateTechnology(Technology technology) {
        if (technology.getName() == null || technology.getName().isBlank()) {
            return Mono.error(new InvalidTechnologyException("El nombre es obligatorio"));
        }
        if (technology.getDescription() == null || technology.getDescription().isBlank()) {
            return Mono.error(new InvalidTechnologyException("La descripción es obligatoria"));
        }
        if (technology.getName().length() > MAX_NAME_LENGTH) {
            return Mono.error(new InvalidTechnologyException("El nombre no puede exceder " + MAX_NAME_LENGTH + " caracteres"));
        }
        if (technology.getDescription().length() > MAX_DESCRIPTION_LENGTH) {
            return Mono.error(new InvalidTechnologyException("La descripción no puede exceder " + MAX_DESCRIPTION_LENGTH + " caracteres"));
        }
        return Mono.empty();
    }
}

// domain/usecase/GetTechnologyUseCase.java
public class GetTechnologyUseCase implements IGetTechnologyServicePort {
    private final ITechnologyPersistencePort persistencePort;
    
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
```

### Capa de Aplicación

#### DTOs

```java
// application/dto/CreateTechnologyRequest.java
public record CreateTechnologyRequest(
    String name,
    String description
) {}

// application/dto/TechnologyResponse.java
public record TechnologyResponse(
    Long id,
    String name,
    String description
) {}
```

#### Mapper de Aplicación

```java
// application/mapper/ITechnologyApplicationMapper.java
@Mapper(componentModel = "spring")
public interface ITechnologyApplicationMapper {
    Technology toDomain(CreateTechnologyRequest request);
    TechnologyResponse toResponse(Technology technology);
}
```

#### Servicio de Aplicación

```java
// application/service/TechnologyApplicationService.java
@Service
public class TechnologyApplicationService {
    private final ICreateTechnologyServicePort createPort;
    private final IGetTechnologyServicePort getPort;
    private final ITechnologyApplicationMapper mapper;
    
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
```

### Capa de Infraestructura - Input

#### Router

```java
// infrastructure/input/rest/TechnologyRouter.java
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
```

#### Handler

```java
// infrastructure/input/rest/TechnologyHandler.java
@Component
public class TechnologyHandler {
    private final TechnologyApplicationService applicationService;
    
    public Mono<ServerResponse> createTechnology(ServerRequest request) {
        return request.bodyToMono(CreateTechnologyRequest.class)
            .flatMap(applicationService::createTechnology)
            .flatMap(response -> ServerResponse.status(HttpStatus.CREATED)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(response));
    }
    
    public Mono<ServerResponse> getTechnologyById(ServerRequest request) {
        Long id = Long.parseLong(request.pathVariable("id"));
        return applicationService.getTechnologyById(id)
            .flatMap(response -> ServerResponse.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(response));
    }
    
    public Mono<ServerResponse> getTechnologiesByIds(ServerRequest request) {
        List<Long> ids = request.queryParam("ids")
            .map(s -> Arrays.stream(s.split(","))
                .map(Long::parseLong)
                .toList())
            .orElse(Collections.emptyList());
        
        return applicationService.getTechnologiesByIds(ids)
            .collectList()
            .flatMap(response -> ServerResponse.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(response));
    }
}
```

### Capa de Infraestructura - Output

#### Entidad R2DBC

```java
// infrastructure/output/mysql/entity/TechnologyEntity.java
@Table("technology")
public class TechnologyEntity {
    @Id
    private Long id;
    private String name;
    private String description;
    
    // Getters, setters
}
```

#### Repositorio

```java
// infrastructure/output/mysql/repository/ITechnologyRepository.java
public interface ITechnologyRepository extends ReactiveCrudRepository<TechnologyEntity, Long> {
    Mono<Boolean> existsByName(String name);
    Flux<TechnologyEntity> findByIdIn(List<Long> ids);
}
```

#### Mapper de Entidad

```java
// infrastructure/output/mysql/mapper/ITechnologyEntityMapper.java
@Mapper(componentModel = "spring")
public interface ITechnologyEntityMapper {
    TechnologyEntity toEntity(Technology technology);
    Technology toDomain(TechnologyEntity entity);
}
```

#### Adaptador

```java
// infrastructure/output/mysql/adapter/TechnologyR2dbcAdapter.java
@Component
public class TechnologyR2dbcAdapter implements ITechnologyPersistencePort {
    private final ITechnologyRepository repository;
    private final ITechnologyEntityMapper mapper;
    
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
```

### Configuración

```java
// infrastructure/configuration/BeanConfiguration.java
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
```

### Manejo de Excepciones

```java
// infrastructure/exceptionhandler/GlobalExceptionHandler.java
@Component
@Order(-2)
public class GlobalExceptionHandler implements WebExceptionHandler {
    
    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        String message = "Error interno del servidor";
        
        if (ex instanceof TechnologyAlreadyExistsException) {
            status = HttpStatus.CONFLICT;
            message = ex.getMessage();
        } else if (ex instanceof TechnologyNotFoundException) {
            status = HttpStatus.NOT_FOUND;
            message = ex.getMessage();
        } else if (ex instanceof InvalidTechnologyException) {
            status = HttpStatus.BAD_REQUEST;
            message = ex.getMessage();
        }
        
        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        
        String json = "{\"message\":\"" + message + "\"}";
        
        return exchange.getResponse()
            .writeWith(Mono.just(exchange.getResponse()
                .bufferFactory()
                .wrap(json.getBytes(StandardCharsets.UTF_8))));
    }
}
```

## Modelos de Datos

### Entidad de Base de Datos

```sql
CREATE TABLE technology (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(90) NOT NULL
);
```

### Diagrama de Modelo

```mermaid
erDiagram
    TECHNOLOGY {
        BIGINT id PK
        VARCHAR_50 name UK
        VARCHAR_90 description
    }
```

## Estructura de Carpetas

```
com.onclass.technology/
├── application/
│   ├── dto/
│   │   ├── CreateTechnologyRequest.java
│   │   └── TechnologyResponse.java
│   ├── mapper/
│   │   └── ITechnologyApplicationMapper.java
│   └── service/
│       └── TechnologyApplicationService.java
├── domain/
│   ├── model/
│   │   └── Technology.java
│   ├── exception/
│   │   ├── TechnologyAlreadyExistsException.java
│   │   ├── TechnologyNotFoundException.java
│   │   └── InvalidTechnologyException.java
│   ├── port/
│   │   ├── api/
│   │   │   ├── ICreateTechnologyServicePort.java
│   │   │   └── IGetTechnologyServicePort.java
│   │   └── spi/
│   │       └── ITechnologyPersistencePort.java
│   └── usecase/
│       ├── CreateTechnologyUseCase.java
│       └── GetTechnologyUseCase.java
└── infrastructure/
    ├── configuration/
    │   └── BeanConfiguration.java
    ├── exceptionhandler/
    │   └── GlobalExceptionHandler.java
    ├── input/
    │   └── rest/
    │       ├── TechnologyRouter.java
    │       └── TechnologyHandler.java
    └── output/
        └── mysql/
            ├── adapter/
            │   └── TechnologyR2dbcAdapter.java
            ├── entity/
            │   └── TechnologyEntity.java
            ├── mapper/
            │   └── ITechnologyEntityMapper.java
            └── repository/
                └── ITechnologyRepository.java
```

## Manejo de Errores

| Excepción                        | Código HTTP     | Escenario          |
| ----------------------------------| -----------------| --------------------|
| TechnologyAlreadyExistsException | 409 Conflict    | Nombre duplicado   |
| TechnologyNotFoundException      | 404 Not Found   | ID no existe       |
| InvalidTechnologyException       | 400 Bad Request | Validación fallida |

## Estrategia de Testing

### Tests Unitarios

Tests para los casos de uso con mocks del puerto de persistencia.

**Frameworks**: JUnit 5, Mockito, reactor-test (StepVerifier)

**Archivos**:
- CreateTechnologyUseCaseTest.java
- GetTechnologyUseCaseTest.java

**Casos a probar**:
- Crear tecnología exitosamente
- Error al crear con nombouterIntegrationTest.java

**Casos a probar**:
- POST /api/technologies - crear tecnología
- POST /api/technologies - error nombre duplicado
- GET /api/technologies/{id} - obtener existente
- GET /api/technologies/{id} - error no encontrado
- GET /api/technologies/by-ids - obtener múltiples

### Dependencias de Testing

```groovy
testImplementation 'org.springframework.boot:spring-boot-starter-test'
testImplementation 'io.projectreactor:reactor-test'
testImplementation 'org.testcontainers:mysql:1.19.3'
testImplementation 'org.testcontainers:r2dbc:1.19.3'
testImplementation 'org.testcontainers:junit-jupiter:1.19.3'
```
