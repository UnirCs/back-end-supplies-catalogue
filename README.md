# back-end-supplies-catalogue

Microservicio de catálogo de la aplicación **UNIR Supplies**. Gestiona el CRUD completo de suministros de oficina, incluyendo sus especificaciones técnicas e imágenes asociadas.

## Tabla de contenidos

- [Arquitectura general](#arquitectura-general)
- [Capa controladora (Controller)](#capa-controladora)
- [Capa de servicio (Service)](#capa-de-servicio)
- [Capa de acceso a datos (Repository)](#capa-de-acceso-a-datos)
- [Modelo relacional de base de datos](#modelo-relacional-de-base-de-datos)
- [Reconstrucción de la base de datos para pruebas](#reconstrucción-de-la-base-de-datos-para-pruebas)
- [Configuración](#configuración)

---

## Arquitectura general

El microservicio sigue una arquitectura en capas clásica de Spring Boot:

```
Controller → Service → Repository → Base de datos MySQL
```

Se registra en **Eureka** como `supplies-catalogue` y utiliza **Spring Data JPA** con **Hibernate** para el acceso a datos. La validación del esquema se realiza con `ddl-auto: validate`.

---

## Capa controladora

Existen **tres controladores REST**, cada uno expuesto bajo una versión diferente de la API. Todos permiten CORS desde cualquier origen.

### `SuppliesController` — `/api/v1/`

Controlador principal con operaciones CRUD completas.

| Método   | Endpoint                    | Descripción                                              | Request Body             | Response                  |
|----------|-----------------------------|----------------------------------------------------------|--------------------------|---------------------------|
| `GET`    | `/api/v1/supplies`          | Lista todos los suministros con stock > 0                | —                        | `GetSuppliesResponseDto`  |
| `GET`    | `/api/v1/supplies/{id}`     | Obtiene un suministro por ID (con specs e imágenes)      | —                        | `GetSupplyResponseDto`    |
| `POST`   | `/api/v1/supplies`          | Crea un nuevo suministro                                 | `WriteSupplyRequestDto`  | `GetSupplyResponseDto`    |
| `PUT`    | `/api/v1/supplies/{id}`     | Reemplaza completamente un suministro                    | `WriteSupplyRequestDto`  | `GetSupplyResponseDto`    |
| `PATCH`  | `/api/v1/supplies/{id}`     | Actualización parcial vía **JSON Merge Patch** (RFC 7386)| JSON parcial (String)    | `GetSupplyResponseDto`    |
| `DELETE` | `/api/v1/supplies/{id}`     | Elimina un suministro                                    | —                        | `204 No Content`          |

### `SuppliesControllerGetWithPredicate` — `/api/v2/`

Búsqueda con filtros dinámicos usando **JPA Specifications**.

| Método | Endpoint            | Parámetros opcionales                                              |
|--------|---------------------|--------------------------------------------------------------------|
| `GET`  | `/api/v2/supplies`  | `name`, `description`, `fullDescription`, `type`, `price`, `stock` |

- Los campos de texto (`name`, `description`, `fullDescription`) filtran con **LIKE** (coincidencia parcial, case-insensitive).
- `type` filtra con **igualdad exacta**.
- `price` filtra con **≤** (menor o igual).
- `stock` filtra con **≥** (mayor o igual).

### `SuppliesControllerGetWithPredicateAndPagination` — `/api/v3/`

Igual que v2 pero con **paginación**.

| Método | Endpoint            | Parámetros adicionales                          |
|--------|---------------------|-------------------------------------------------|
| `GET`  | `/api/v3/supplies`  | `pageSize` (default: 5), `page` (default: 0)    |

### Manejo de errores — `SuppliesControllerAdvice`

El `@ControllerAdvice` captura `SupplyNotFoundException` y devuelve un **404 Not Found** con un cuerpo `ErrorResponse`:

```json
{
  "details": "Supply not found with id: 42"
}
```

### DTOs

| DTO                       | Uso                                                        |
|---------------------------|------------------------------------------------------------|
| `GetSuppliesResponseDto`  | Lista de suministros (vista resumida sin specs ni imágenes) |
| `GetSupplyResponseDto`    | Detalle completo de un suministro (con specs e imágenes)    |
| `SupplyDto`               | Vista resumida de un suministro (id, name, description, type, price, stock) |
| `WriteSupplyRequestDto`   | Cuerpo de creación/actualización (incluye specs e imágenes) |
| `SpecificationDto`        | Par clave-valor de una especificación (`specKey`, `specValue`) |
| `ErrorResponse`           | Respuesta de error genérica                                 |

---

## Capa de servicio

Cada operación de negocio está separada en su propio servicio:

### `GetSuppliesService`

- `getSupplies()`: Obtiene todos los suministros con stock > 0 usando `findAvailableSupplies()` (JPQL).
- `getSupply(Integer id)`: Obtiene un suministro por ID con detalle completo (especificaciones e imágenes). Lanza `SupplyNotFoundException` si no existe.

### `GetSuppliesWithPredicateService`

- `getSupplies(name, description, fullDescription, type, price, stock)`: Si se proporciona al menos un filtro, construye una `Specification` dinámica; si no, devuelve todos los disponibles.

### `GetSuppliesWithPredicateAndPaginationService`

- Igual que el anterior pero delega en `SupplyRepository.getSupplies(...)` con parámetros `pageSize` y `page` para paginación.

### `CreateSuppliesService`

- `createSupply(WriteSupplyRequestDto)`: Crea la entidad `Supply` junto con sus `SupplySpecification` e `SupplyImage` asociadas. Gracias a `CascadeType.ALL`, las entidades hijas se persisten automáticamente. Operación `@Transactional`.

### `ModifySuppliesService`

- `modifySupply(Integer id, WriteSupplyRequestDto)`: **PUT** — Reemplaza completamente el suministro. Elimina las specs e imágenes antiguas y crea las nuevas.
- `modifySupply(Integer id, String jsonPart)`: **PATCH** — Aplica un **JSON Merge Patch** (RFC 7386) usando la librería `json-patch`. Convierte el suministro existente a JSON, aplica el merge patch y persiste el resultado.

### `DeleteSuppliesService`

- `deleteSupply(int id)`: Verifica existencia y elimina. Las specs e imágenes se eliminan por cascada (`ON DELETE CASCADE`). Lanza `SupplyNotFoundException` si no existe.

### `SupplyMapper` (Utilidad)

Componente de mapeo entre entidades JPA y DTOs. Gestiona también la eliminación y re-creación de especificaciones e imágenes al actualizar un suministro (borra las antiguas con `deleteBySupplyId` y crea las nuevas).

---

## Capa de acceso a datos

### Repositorios JPA

| Repositorio                  | Entidad              | Hereda de                                                            | Funcionalidad destacada                                |
|------------------------------|----------------------|----------------------------------------------------------------------|--------------------------------------------------------|
| `SupplyJpaRepository`        | `Supply`             | `JpaRepository`, `JpaSpecificationExecutor`, `PagingAndSortingRepository` | Consultas JPQL, nativas, derivadas y Specifications    |
| `SpecificationJpaRepository` | `SupplySpecification`| `JpaRepository`                                                      | `findBySupplyId`, `deleteBySupplyId` (query nativa)    |
| `ImageJpaRepository`         | `SupplyImage`        | `JpaRepository`                                                      | `findBySupplyId`, `deleteBySupplyId` (query nativa)    |

### `SupplyRepository` (Repositorio compuesto)

Clase `@Repository` que encapsula la lógica de construcción de `Specification` dinámicas y paginación. Métodos principales:

- `getSupplies()` — Devuelve suministros disponibles (stock > 0).
- `getSupplies(size, page)` — Paginación simple sin filtros.
- `getSupplies(name, description, ..., stock)` — Búsqueda con filtros dinámicos.
- `getSupplies(name, description, ..., stock, pageSize, page)` — Búsqueda con filtros + paginación.

### Consultas disponibles en `SupplyJpaRepository`

| Método                          | Tipo        | Descripción                                        |
|---------------------------------|-------------|----------------------------------------------------|
| `findAvailableSupplies()`       | JPQL        | Suministros con stock > 0                          |
| `findAvailableSuppliesNative()` | SQL nativa  | Equivalente nativa de la anterior                  |
| `findAllWithDetails()`          | JPQL        | Todos los suministros con JOIN FETCH de specs e imágenes |
| `findAllWithDetailsNative()`    | SQL nativa  | Equivalente nativa con LEFT JOIN                   |
| `findByTypeIgnoreCase(type)`    | Derivada    | Filtro por tipo (case-insensitive)                 |
| `findByNameContainingIgnoreCase(name)` | Derivada | Búsqueda parcial por nombre                  |

### Sistema de predicados dinámicos (JPA Specifications)

El paquete `repository.predicate` implementa un motor de consultas dinámicas:

- **`SearchCriteria<T>`**: Implementa `Specification<T>`, acumula `SearchStatement` y genera predicados JPA en `toPredicate()`.
- **`SearchStatement`**: Tripleta `(key, value, operation)`.
- **`SearchOperation`**: Enum con operaciones: `GREATER_THAN`, `LESS_THAN`, `GREATER_THAN_EQUAL`, `LESS_THAN_EQUAL`, `NOT_EQUAL`, `EQUAL`, `MATCH` (LIKE), `MATCH_END`.
- **`SearchFields`**: Constantes con los nombres de campos de la entidad `Supply`.

---

## Modelo relacional de base de datos

```
┌──────────────────────────┐
│         supply           │
├──────────────────────────┤
│ id          INTEGER (PK) │──────┐
│ name        VARCHAR(255) │      │
│ description VARCHAR(500) │      │
│ full_description TEXT    │      │
│ type        VARCHAR(100) │      │
│ price       DECIMAL(10,2)│      │
│ stock       INTEGER      │      │
│ created_at  TIMESTAMP    │      │
│ updated_at  TIMESTAMP    │      │
└──────────────────────────┘      │
                                  │
        ┌─────────────────────────┼─────────────────────────┐
        │ 1:N                     │                    1:N   │
        ▼                         │                         ▼
┌───────────────────────┐         │         ┌───────────────────────┐
│        spec           │         │         │       image           │
├───────────────────────┤         │         ├───────────────────────┤
│ id        INTEGER (PK)│         │         │ id        INTEGER (PK)│
│ supply_id INTEGER (FK) │─────────┘─────────│ supply_id INTEGER (FK)│
│ spec_key  VARCHAR(100) │                   │ image_url VARCHAR(500)│
│ spec_value VARCHAR(255)│                   └───────────────────────┘
├───────────────────────┤
│ UK(supply_id, spec_key)│
└───────────────────────┘
```

### Relaciones

- **`supply` → `spec`**: Relación **1:N**. Cada suministro puede tener múltiples especificaciones. Clave única compuesta `(supply_id, spec_key)` para evitar duplicados. Cascade `ON DELETE CASCADE`.
- **`supply` → `image`**: Relación **1:N**. Cada suministro puede tener múltiples imágenes. Cascade `ON DELETE CASCADE`.

### Entidades JPA

| Entidad              | Tabla    | Relaciones                                                  |
|----------------------|----------|-------------------------------------------------------------|
| `Supply`             | `supply` | `@OneToMany` → `SupplySpecification`, `@OneToMany` → `SupplyImage` (Lazy, CascadeType.ALL) |
| `SupplySpecification`| `spec`   | `@ManyToOne` → `Supply` (Lazy)                              |
| `SupplyImage`        | `image`  | `@ManyToOne` → `Supply` (Lazy)                              |

---

## Reconstrucción de la base de datos para pruebas

Los scripts SQL se encuentran en `src/main/resources/db/`. Deben ejecutarse en el siguiente orden sobre una instancia de **MySQL**:

### Paso 1: Crear el esquema y las tablas

```bash
mysql -u root -p < src/main/resources/db/schema.sql
```

Este script:
- Crea el schema `supplies_catalogue`.
- Crea las tablas `supply`, `spec` e `image` con sus claves foráneas y restricciones.

### Paso 2: (Opcional) Crear índices de rendimiento

```bash
mysql -u root -p supplies_catalogue < src/main/resources/db/indices.sql
```

Crea índices en:
- `supply`: `type`, `name`, `stock`, `price`
- `spec`: `supply_id`, `spec_key`
- `image`: `supply_id`

### Paso 3: Insertar datos de ejemplo

```bash
mysql -u root -p supplies_catalogue < src/main/resources/db/ejemplos.sql
```

Inserta **100 suministros de oficina** con:
- 2 especificaciones por suministro (200 registros en `spec`)
- 1 imagen por suministro (100 registros en `image`)

### Script completo (one-liner)

```bash
mysql -u root -p < src/main/resources/db/schema.sql && \
mysql -u root -p supplies_catalogue < src/main/resources/db/indices.sql && \
mysql -u root -p supplies_catalogue < src/main/resources/db/ejemplos.sql
```

### Reconstrucción desde cero (drop + create)

Si la base de datos ya existe y quieres reconstruirla:

```bash
mysql -u root -p -e "DROP SCHEMA IF EXISTS supplies_catalogue;" && \
mysql -u root -p < src/main/resources/db/schema.sql && \
mysql -u root -p supplies_catalogue < src/main/resources/db/indices.sql && \
mysql -u root -p supplies_catalogue < src/main/resources/db/ejemplos.sql
```

---

## Configuración

Variables de entorno configurables (`application.yml`):

| Variable      | Valor por defecto                              | Descripción                  |
|---------------|------------------------------------------------|------------------------------|
| `DB_URL`      | `jdbc:mysql://localhost:3306/supplies_catalogue`| URL de conexión JDBC         |
| `DB_DRIVER`   | `com.mysql.cj.jdbc.Driver`                     | Driver JDBC                  |
| `DB_USER`     | `root`                                         | Usuario de base de datos     |
| `DB_PASSWORD` | `mysql`                                        | Contraseña de base de datos  |
| `EUREKA_URL`  | `http://localhost:8761/eureka`                 | URL del servidor Eureka      |

El servicio se registra en Eureka con el nombre de instancia `unir-supplies-catalogue`.
