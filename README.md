# Library App

API REST para administrar el catálogo de una biblioteca y gestionar la cola de préstamos, los préstamos a usuarios y las devoluciones de libros.

## Tecnologías

- Java 8
- Spring Boot 2.7
- Spring Web, Spring Data JPA, Spring Security y Bean Validation
- H2 como base de datos local basada en archivos
- Maven Wrapper para compilar y ejecutar el proyecto

## Requisitos

- JDK 8 o compatible
- No es necesario instalar Maven: el repositorio incluye Maven Wrapper

## Ejecución

Los comandos se ejecutan desde la carpeta `libraryApp`, donde se encuentra el proyecto Maven:

```bash
cd libraryApp
./mvnw spring-boot:run
```

En Windows, se puede usar:

```powershell
cd libraryApp
.\mvnw.cmd spring-boot:run
```

La API queda disponible en `http://localhost:8080`. Sus rutas `/api/books/**` requieren autenticación HTTP Basic; la configuración de desarrollo se encuentra en `src/main/resources/application.properties`. Cambie las credenciales antes de exponer la aplicación fuera de un entorno local.

La base de datos H2 se guarda en `libraryApp/data/librarydb`. El esquema y los datos iniciales se configuran en `src/main/resources/schema.sql` y `src/main/resources/data.sql`.

## API principal

Todas las rutas están bajo `/api/books`:

| Método | Ruta | Descripción |
| --- | --- | --- |
| `GET` | `/api/books` | Lista los libros |
| `GET` | `/api/books/{id}` | Busca un libro por ID |
| `GET` | `/api/books/title/{title}` | Busca un libro por título |
| `GET` | `/api/books/authors` | Lista los autores |
| `POST` | `/api/books` | Agrega un libro |
| `PUT` | `/api/books/{id}` | Actualiza un libro |
| `DELETE` | `/api/books/{id}` | Elimina un libro por ID |
| `POST` | `/api/books/loan-queue/{id}` | Agrega un libro a la cola de préstamos |
| `GET` | `/api/books/loan-queue` | Consulta la cola |
| `GET` | `/api/books/loan-queue/next` | Consulta el próximo libro de la cola |
| `POST` | `/api/books/loans/{userName}` | Presta el próximo libro a un usuario |
| `GET` | `/api/books/loans` | Consulta los libros prestados agrupados por usuario |
| `DELETE` | `/api/books/loans/{id}` | Registra la devolución de un libro |

## Pruebas

Desde `libraryApp`, ejecuta:

```bash
./mvnw test
```

En Windows:

```powershell
.\mvnw.cmd test
```

## Estructura del repositorio

```text
libraryApp/
├── pom.xml
├── mvnw / mvnw.cmd
├── data/                         # Base H2 local
└── src/
    ├── main/
    │   ├── java/com/juand/libraryApp/
    │   │   ├── config/           # Configuración de seguridad
    │   │   ├── controller/       # Endpoints REST de libros y préstamos
    │   │   ├── dto/              # Objetos de transferencia de datos
    │   │   ├── exception/        # Manejo de errores y excepciones
    │   │   ├── model/            # Entidades de dominio
    │   │   ├── repository/       # Acceso a datos con Spring Data JPA
    │   │   └── service/          # Lógica de negocio
    │   └── resources/            # Configuración y scripts SQL
    └── test/                     # Pruebas automatizadas
postman/                          # Recursos de Postman
```
