# Proyecto Entrega Final - Java Back End (Talento Tech)

API REST desarrollada con **Java + Spring Boot** para la gestión de productos, categorías y pedidos, con persistencia en **MySQL**.

## Tecnologías

- Java 17
- Spring Boot
- Spring Data JPA (Hibernate)
- MySQL
- Maven (wrapper incluido: `mvnw`)

## Estructura del proyecto

El código está organizado por capas:

- `controller/`: endpoints REST
- `service/`: lógica de negocio
- `repositorios/`: acceso a datos (Spring Data JPA)
- `model/`: entidades JPA
- `dto/`: objetos de transferencia de datos
- `excepciones/`: excepciones personalizadas y manejo global de errores
- `config/`: configuración (CORS)
- `util/`: validaciones

## Requisitos previos

- Java 17 instalado
- MySQL en ejecución
- Base de datos creada (por defecto: `tiendaTechLab`)

Ejemplo para crear la base:

```sql
CREATE DATABASE tiendaTechLab;
```

## Configuración

La configuración se encuentra en `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/tiendaTechLab
spring.datasource.username=root
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

Ajustá `username` y `password` según tu entorno local.

> `ddl-auto=update` permite que Hibernate cree/actualice tablas automáticamente al iniciar la aplicación.

## Cómo ejecutar el proyecto

Desde la raíz del proyecto:

```bash
./mvnw spring-boot:run
```

En Windows (PowerShell/CMD):

```bash
mvnw.cmd spring-boot:run
```

La API queda disponible en:

- `http://localhost:8080`

## Frontend (opcional)

La carpeta `front/` contiene una interfaz simple (HTML/CSS/JS) para gestionar productos y crear pedidos.

- Abrir `front/index.html` (recomendado con Live Server en `http://127.0.0.1:5500`).
- El front consume la API en `http://localhost:8080`.

## Endpoints

### Productos

| Método | Endpoint | Descripción | Respuesta esperada |
|---|---|---|---|
| GET | `/productos` | Lista todos los productos | 200 |
| GET | `/productos/{id}` | Obtiene un producto por ID | 200 / 404 |
| GET | `/productos?nombre=texto` | Busca productos por nombre (contiene, sin distinguir mayúsculas) | 200 |
| GET | `/productos/categoria/{categoria}` | Lista productos por nombre de categoría | 200 |
| GET | `/productos/valor-inventario` | Calcula el valor total del inventario | 200 |
| GET | `/productos/con-categoria` | Lista productos con el nombre de su categoría (DTO) | 200 |
| POST | `/productos` | Crea un producto | 201 / 400 / 409 |
| PUT | `/productos/{id}` | Actualiza un producto existente | 200 / 400 / 404 / 409 |
| DELETE | `/productos/{id}` | Elimina un producto | 204 / 404 / 409 |

#### Ejemplo POST/PUT `/productos`

```json
{
  "nombre": "Café Premium",
  "precio": 3500.00,
  "stock": 10,
  "categoria": {
    "id": 1
  }
}
```

### Categorías

| Método | Endpoint | Descripción | Respuesta esperada |
|---|---|---|---|
| GET | `/categorias` | Lista todas las categorías | 200 |

### Pedidos

| Método | Endpoint | Descripción | Respuesta esperada |
|---|---|---|---|
| GET | `/pedidos` | Lista todos los pedidos | 200 |
| GET | `/pedidos/{id}` | Obtiene un pedido por ID | 200 / 404 |
| POST | `/pedidos` | Crea un pedido (valida stock y descuenta unidades) | 201 / 400 / 404 |

#### Ejemplo POST `/pedidos`

```json
{
  "items": [
    { "productoId": 1, "cantidad": 2 },
    { "productoId": 2, "cantidad": 1 }
  ]
}
```

## Validaciones y manejo de errores

- Validaciones de datos (nombre, precio, stock, categoría, cantidad de pedido).
- Excepciones personalizadas:
  - `ProductoNoEncontradoException`
  - `ProductoDuplicadoException`
  - `StockInsuficienteException`
  - `RecursoNoEncontradoException`
- Manejo centralizado de errores con `@RestControllerAdvice` (`GlobalExceptionHandler`).

### Códigos HTTP utilizados

- `200 OK`: consultas y actualizaciones exitosas
- `201 Created`: recurso creado correctamente
- `204 No Content`: eliminación exitosa
- `400 Bad Request`: datos inválidos o stock insuficiente
- `404 Not Found`: recurso no encontrado
- `409 Conflict`: duplicados o conflictos de integridad de datos

## Pruebas rápidas

Podés probar los endpoints con:

- El archivo `post.http` (VS Code REST Client)
- `curl`
- El frontend incluido en `front/`
