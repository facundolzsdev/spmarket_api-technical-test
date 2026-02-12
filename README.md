# Supermarket API - Spring Boot

[![Java](https://img.shields.io/badge/Java-17-blue.svg)](https://openjdk.org/projects/jdk/17/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.4-brightgreen)](https://spring.io/projects/spring-boot)
[![Docker](https://img.shields.io/badge/Docker-✓-2496ED)](https://www.docker.com/)

## Descripción

API REST para la gestión de un supermercado. Permite administrar productos, sucursales, ventas y estadísticas.  
Desarrollada como **prueba técnica** profesional, aplicando buenas prácticas: DTOs con records, mapeo con MapStruct, validaciones, manejo global de errores, pruebas con Postman y despliegue con Docker.

### Características principales

- ✅ **CRUD completo** de Productos y Sucursales.
- ✅ **Registro de ventas** con validación de stock y actualización automática del inventario.
- ✅ **Anulación de ventas** (cambio de estado a `VOIDED`) con restauración de stock.
- ✅ **Cálculo de estadísticas**:
  - Producto más vendido (dos implementaciones: **Java Streams** y **JPQL nativa**).
- ✅ **Manejo global de errores** con códigos HTTP apropiados y mensajes claros.
- ✅ **Documentación de API** (colección Postman incluida).
- ✅ **Despliegue con Docker** (Dockerfile + docker-compose).

---

## Tecnologías utilizadas

| Tecnología          | Propósito                              |
|---------------------|----------------------------------------|
| Java 17             | Lenguaje principal                    |
| Spring Boot 3       | Framework web y DI                   |
| Spring Data JPA     | Persistencia y repositorios          |
| MySQL / H2          | Base de datos (H2 para desarrollo. MySQL para producción)   |
| MapStruct           | Mapeo entidad ↔ DTO                 |
| Lombok              | Reducción de código boilerplate     |
| Maven               | Gestión de dependencias             |
| Docker / Compose    | Contenerización y orquestación      |
| Postman             | Pruebas de endpoints                |

---

## Estructura del Proyecto

### Estructura General

* **`spmarket-api/`**
    * 📄 `docker-compose.yml`: Orquestación de contenedores (app + db).
    * 📄 `README.md`: Documentación principal.
    * 📁 `files/`: Recursos complementarios (diagramas, Postman).
    * 📁 `spmarket/`: Código fuente del backend Spring Boot.
        * 📄 `pom.xml`: Configuración de Maven y dependencias.
        * 📄 `Dockerfile`: Construcción de imagen Docker.
        * 📁 `.mvn/`: Wrapper de Maven (permite compilar sin instalación local).
        * 📁 `src/`: Código fuente (ver estructura detallada abajo).

### Estructura del Paquete Java (`spmarket/src/main/java/com/fdev/spmarket/`)

* **`com.fdev.spmarket/`**
    * 📁 `controller/`: Controladores REST (Endpoints API).
    * 📁 `exception/`: Definición de excepciones personalizadas.
    * 📁 `handler/`: Manejador global de excepciones (`GlobalExceptionHandler`).
    * 📁 `mapper/`: Interfaces MapStruct para conversión entre DTOs y Entidades.
    * 📁 `model/`: **Modelos de datos**
        * 📁 `domain/`: Entidades JPA (representación de tablas en BD).
        * 📁 `dto/`: Data Transfer Objects (Records para peticiones/respuestas).
        * 📁 `enums/`: Enumeraciones (ej. `SaleState`).
    * 📁 `repository/`: Repositorios JPA (interacción con la base de datos).
    * 📁 `service/`: Lógica de negocio de la aplicación.
    * 📄 `SpMarketApp.java`: Clase principal de inicio de Spring Boot.

---

## Diagramas

Para facilitar la comprensión de la arquitectura y el flujo del proyecto, se incluyen tres diagramas:

1. **Modelo de datos**: entidades JPA y sus relaciones (OneToMany, ManyToOne...).
2. **Capas de mapeo**: interfaces mapper y su correspondencia con DTOs.
3. **Manejo global de errores**: flujo de excepciones desde el service hasta el handler y respuesta JSON.

Los diagramas se encuentran en la carpeta [`/files/diagrams`](files/diagrams).

---

## Decisiones técnicas y mejoras (vs. versión original)

Este proyecto está **inspirado en el video de TodoCode Academy "*RESUELVO una PRUEBA TÉCNICA de JAVA SPRING BOOT de una empresa REAL en 3 horas*"** ([ver acá](https://www.youtube.com/watch?v=l-Bl45I6UEY&t=11490s)), pero **no es una copia** del mismo. Se tomaron decisiones conscientes para aplicar buenas prácticas, mejorar la mantenibilidad y acercar el código a un entorno profesional. 

Las principales diferencias son:

### Mapeo de objetos

| Decisión adoptada | Enfoque original | Beneficio |
|-------------------|------------------|-----------|
| **MapStruct con interfaces separadas** por entidad | Mapper manual en una sola clase (sin responsabilidad única) | Código generado en compilación, sin reflection, más limpio y testeable |
| **Método `getSubTotal()` en la entidad `SaleDetail`** | Cálculo de subtotal dentro del `toDTO()` de `Venta` | Responsabilidad única, reutilizable, testable |

### DTOs y validaciones

| Decisión adoptada | Enfoque original | Beneficio |
|-------------------|------------------|-----------|
| **DTOs con `record` (inmutables)** y validaciones con Bean Validation | Clases con Lombok, sin validaciones declarativas | Inmutabilidad, código conciso, validaciones automáticas |
| **DTOs separados por operación** (`CreateSaleDTO`, `SaleResponseDTO`, etc.) | Un mismo DTO para lectura, creación y actualización | Mayor cohesión, evita campos innecesarios en cada operación |
| **Mensajes de validación externalizados** en `messages.properties` | Mensajes hardcodeados en excepciones | Internacionalización, mantenimiento centralizado |

### Modelo de datos

| Decisión adoptada | Enfoque original | Beneficio |
|-------------------|------------------|-----------|
| **`total` calculado dinámicamente** (`@Transient`) en `Sale` | `total` persistido como columna en la base de datos | Consistencia, evita desincronización con los detalles |
| **`Set<SaleDetail>` en lugar de `List`** | `List<DetalleVenta>` | Evita duplicados lógicos (mismo producto dos veces), mejor rendimiento en búsquedas |
| **`equals/hashCode` basado solo en producto** | No implementado o por defecto | Permite que el `Set` funcione correctamente según la regla de negocio |

### Lógica de negocio (Servicios)

| Decisión adoptada | Enfoque original | Beneficio |
|-------------------|------------------|-----------|
| **Servicios sin interfaces** (inyección directa) | Interfaces + clases implementadoras | Menos *boilerplate*, suficiente para CRUD simple (YAGNI) |
| **Inyección por constructor con Lombok** (`@RequiredArgsConstructor`) | Field injection con `@Autowired` | Inmutabilidad, testabilidad, claridad de dependencias |
| **Logging con `@Slf4j`** en bloques relevantes | Sin logging | Trazabilidad, debugging simplificado |
| **Solo se puede anular una venta** (cambio de estado a `VOIDED`) | Permitía modificar cualquier campo de la venta | Refleja la realidad del negocio: una venta registrada es inmutable |
| **Eliminación restringida a ventas anuladas** | Eliminación directa sin validación | Protege la integridad de los datos |

### Controladores y manejo de errores

| Decisión adoptada | Enfoque original | Beneficio |
|-------------------|------------------|-----------|
| **Endpoint específico `POST /{id}/void`** para anular ventas | Actualización genérica con `PUT` | Semántica REST clara, validación simplificada |
| **Global exception handler** con `@RestControllerAdvice` | Excepciones propagadas sin formato consistente | Respuestas de error uniformes y códigos HTTP adecuados |
| **Excepciones personalizadas** (`ResourceNotFoundException`, `InsufficientStockException`, `BusinessException`) | Uso de excepciones genéricas (`NotFoundException`) | Semántica clara, manejo diferenciado por tipo de error |

### Estadísticas: producto más vendido

| Decisión adoptada | Enfoque original | Beneficio |
|-------------------|------------------|-----------|
| **Dos implementaciones coexistiendo** | Solo se implementó una forma (en el tutorial no hay este extra) | Cumple el requisito de Streams y aporta la solución óptima |
| • **JPQL nativa** (`SaleDetailRepository`) – óptima | – | Consulta eficiente a nivel base de datos, uso de `GROUP BY`, `SUM` y `LIMIT` |
| • **Java Streams** (`StatsService`) – requerida | – | Demuestra programación funcional, procesamiento en memoria |
| **Endpoints separados** (`/streams/most-sold` y `/query/most-sold`) | – | Permite probar y comparar ambos enfoques |

---

Estas decisiones buscan **acercar el proyecto a prácticas más habituales en entornos profesionales**, sin desmerecer el enfoque didáctico del tutorial original, el cual —por limitaciones de tiempo y objetivos pedagógicos— simplifica ciertos aspectos. 
El resultado es un código más alineado con los estándares actuales de la industria, manteniendo la esencia del desafío planteado.

Agradezco a **TodoCode Academy** y a la **Ing. Luisina de Paula** por el material brindado y la inspiración generada. Este proyecto no sería posible sin su excelente labor educativa.
