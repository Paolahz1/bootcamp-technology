# Documento de Requisitos

## Introducción

Este documento define los requisitos para el microservicio de Tecnología del sistema On-Class. El microservicio gestiona las tecnologías disponibles en la plataforma y es consumido por el microservicio de Capacidad a través de WebClient para obtener información de tecnologías asociadas a cada capacidad. Se implementará utilizando Spring WebFlux con arquitectura hexagonal, RouterFunctions y R2DBC para MySQL.

## Glosario

- **Technology**: Entidad de dominio que representa una tecnología en el sistema On-Class
- **Sistema**: El microservicio de Tecnología
- **TechnologyRepository**: Puerto de persistencia para operaciones de base de datos
- **CreateTechnologyUseCase**: Caso de uso para crear nuevas tecnologías
- **GetTechnologyUseCase**: Caso de uso para consultar tecnologías
- **TechnologyRouter**: Componente que define las rutas HTTP usando RouterFunctions
- **TechnologyHandler**: Componente que maneja las peticiones HTTP

## Requisitos

### Requisito 1: Crear Tecnología

**Historia de Usuario:** Como administrador del sistema, quiero crear nuevas tecnologías, para que puedan ser asociadas a capacidades y cursos.

#### Criterios de Aceptación

1. WHEN un usuario envía una petición POST a /api/technologies con nombre y descripción válidos THEN el Sistema SHALL crear la tecnología y retornar código 201 con los datos de la tecnología creada incluyendo su ID
2. WHEN un usuario intenta crear una tecnología con un nombre que ya existe THEN el Sistema SHALL rechazar la petición y retornar código 409 con mensaje de error descriptivo
3. WHEN un usuario intenta crear una tecnología con nombre vacío o nulo THEN el Sistema SHALL rechazar la petición y retornar código 400 con mensaje de error descriptivo
4. WHEN un usuario intenta crear una tecnología con descripción vacía o nula THEN el Sistema SHALL rechazar la petición y retornar código 400 con mensaje de error descriptivo
5. WHEN un usuario intenta crear una tecnología con nombre mayor a 50 caracteres THEN el Sistema SHALL rechazar la petición y retornar código 400 indicando el límite excedido
6. WHEN un usuario intenta crear una tecnología con descripción mayor a 90 caracteres THEN el Sistema SHALL rechazar la petición y retornar código 400 indicando el límite excedido

### Requisito 2: Obtener Tecnología por ID

**Historia de Usuario:** Como microservicio de Capacidad, quiero obtener una tecnología por su ID, para poder validar y mostrar información de tecnologías asociadas a capacidades.

#### Criterios de Aceptación

1. WHEN un cliente envía una petición GET a /api/technologies/{id} con un ID existente THEN el Sistema SHALL retornar código 200 con los datos completos de la tecnología
2. WHEN un cliente envía una petición GET a /api/technologies/{id} con un ID inexistente THEN el Sistema SHALL retornar código 404 con mensaje indicando que la tecnología no fue encontrada

### Requisito 3: Obtener Múltiples Tecnologías por IDs

**Historia de Usuario:** Como microservicio de Capacidad, necesito obtener múltiples tecnologías por sus IDs en una sola petición, para mostrar la información de tecnologías (nombre e ID) asociadas a cada capacidad.

#### Criterios de Aceptación

1. WHEN un cliente envía una petición GET a /api/technologies/by-ids con una lista de IDs válidos THEN el Sistema SHALL retornar código 200 con la lista de tecnologías encontradas
2. WHEN un cliente envía una petición GET a /api/technologies/by-ids con algunos IDs inexistentes THEN el Sistema SHALL retornar solo las tecnologías que existen sin generar error
3. WHEN un cliente envía una petición GET a /api/technologies/by-ids con lista vacía THEN el Sistema SHALL retornar código 200 con lista vacía

### Requisito 4: Arquitectura Hexagonal

**Historia de Usuario:** Como desarrollador, quiero que el microservicio siga arquitectura hexagonal, para mantener el dominio desacoplado de la infraestructura.

#### Criterios de Aceptación

1. THE Sistema SHALL implementar el modelo de dominio Technology sin anotaciones de frameworks
2. THE Sistema SHALL definir puertos de entrada (API) como interfaces para los casos de uso
3. THE Sistema SHALL definir puertos de salida (SPI) como interfaces para la persistencia
4. THE Sistema SHALL implementar adaptadores de entrada usando RouterFunctions y Handler
5. THE Sistema SHALL implementar adaptadores de salida usando R2DBC para MySQL
6. THE Sistema SHALL mantener las validaciones de reglas de negocio en la capa de dominio (casos de uso)

### Requisito 5: Programación Reactiva

**Historia de Usuario:** Como arquitecto del sistema, quiero que el microservicio sea completamente reactivo, para maximizar el rendimiento y la escalabilidad.

#### Criterios de Aceptación

1. THE Sistema SHALL retornar Mono<T> para operaciones que devuelven un solo elemento
2. THE Sistema SHALL retornar Flux<T> para operaciones que devuelven múltiples elementos
3. THE Sistema SHALL usar R2DBC para conexiones reactivas a MySQL
4. THE Sistema SHALL usar WebFlux RouterFunctions en lugar de @RestController

### Requisito 6: Documentación API

**Historia de Usuario:** Como desarrollador consumidor, quiero acceder a la documentación Swagger del API, para entender cómo consumir los endpoints correctamente.

#### Criterios de Aceptación

1. WHEN un usuario accede a /swagger-ui.html THEN el Sistema SHALL mostrar la interfaz de Swagger UI con todos los endpoints documentados
2. WHEN un usuario accede a /api-docs THEN el Sistema SHALL retornar la especificación OpenAPI en formato JSON
3. THE Sistema SHALL documentar todos los endpoints con sus parámetros, respuestas y códigos de error

### Requisito 7: Manejo de Excepciones

**Historia de Usuario:** Como consumidor del API, quiero recibir mensajes de error claros y consistentes, para poder manejar los errores apropiadamente.

#### Criterios de Aceptación

1. WHEN ocurre una excepción TechnologyAlreadyExistsException THEN el Sistema SHALL retornar código 409 con mensaje descriptivo
2. WHEN ocurre una excepción TechnologyNotFoundException THEN el Sistema SHALL retornar código 404 con mensaje descriptivo
3. WHEN ocurre una excepción InvalidTechnologyException THEN el Sistema SHALL retornar código 400 con mensaje descriptivo
4. THE Sistema SHALL implementar un GlobalExceptionHandler para manejar todas las excepciones de forma centralizada
