# FakeStore Product Management System

## Project overview

A Spring Boot REST API for managing products stored in MySQL, with a separate read-only integration to the public [FakeStore API](https://fakestoreapi.com). Local product CRUD data and external FakeStore data use separate services, DTOs, and routes.

## Technology stack

- Java 17
- Spring Boot 3.5.0
- Spring Web and Spring `RestClient`
- Spring Data JPA and Hibernate
- MySQL
- Jakarta Bean Validation
- Maven
- JUnit 5, Mockito, and Spring MVC Test
- Postman
- Git and GitHub

## Architecture

HTTP requests pass through controllers to services. The product service uses a Spring Data repository for local database operations. Controllers exchange request/response DTOs rather than exposing JPA entities. The external API has its own client, service, and response DTOs.

## Folder structure

```text
src/
├── main/
│   ├── java/com/example/fakestore/
│   │   ├── config/       # FakeStore RestClient and timeouts
│   │   ├── controller/  # Local CRUD and external API routes
│   │   ├── dto/         # Request, response, pagination, and error DTOs
│   │   ├── entity/      # JPA entities
│   │   ├── exception/   # Custom exceptions and global error handling
│   │   ├── repository/  # Spring Data repositories
│   │   └── service/     # Business logic and external API access
│   └── resources/
│       ├── application.properties
│       └── application-local.properties
└── test/java/com/example/fakestore/
    ├── controller/
    └── service/

postman/collections/     # Importable Postman collection
```

## Prerequisites

- JDK 17
- Maven 3.9 or later
- MySQL 8 or later, running locally or reachable at the configured JDBC URL
- Git
- Postman (optional, for manual API checks)

Verify Java and Maven in the VS Code PowerShell terminal:

```powershell
java -version
mvn -version
git --version
```

Maven must report Java 17. If more than one JDK is installed, point this terminal at JDK 17 before running Maven:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
mvn -version
```

Adjust the JDK folder to match your local installation.

## Database setup

Create the database using MySQL Workbench or a MySQL client:

```sql
CREATE DATABASE fakestore_db;
```

The application does not create the database itself. Configure the MySQL username and password using environment variables; credentials are not stored in the repository. `DB_URL` is optional and defaults to `jdbc:mysql://localhost:3306/fakestore_db`.

## Environment variable configuration

In the VS Code PowerShell terminal, set values for the current session. Replace the username and password placeholders with your own local MySQL credentials; do not put real credentials in source files or commit them.

```powershell
$env:DB_USERNAME = 'your_mysql_username'
$env:DB_PASSWORD = 'your_mysql_password'
$env:DB_URL = 'jdbc:mysql://localhost:3306/fakestore_db'
```

`DB_URL` is optional and defaults to `jdbc:mysql://localhost:3306/fakestore_db`. The FakeStore API base URL defaults to `https://fakestoreapi.com`; set `FAKESTORE_API_BASE_URL` to override it. Connect and read timeouts default to 3 and 5 seconds.

## Application startup instructions

From the project root, activate the local profile and start the application:

```powershell
$env:SPRING_PROFILES_ACTIVE = 'local'
mvn spring-boot:run
```

The `local` profile sets `spring.jpa.hibernate.ddl-auto=update` for local development. The default profile uses `validate` and will not automatically change a production schema. Keep `DB_USERNAME` and `DB_PASSWORD` set in the same terminal session used to launch the application.

## API endpoint documentation

### Locally persisted MySQL products

| Method | Endpoint | Success | Description |
|---|---|---:|---|
| `POST` | `/api/products` | 201 | Create a product; response includes a `Location` header |
| `GET` | `/api/products` | 200 | Retrieve a page of products |
| `GET` | `/api/products/{id}` | 200 | Retrieve one local product |
| `PUT` | `/api/products/{id}` | 200 | Replace the fields of a local product |
| `DELETE` | `/api/products/{id}` | 204 | Delete a local product; no response body |

### Sample requests and responses

Example create request:

```http
POST /api/products
Content-Type: application/json
```

```json
{
  "title": "Desk lamp",
  "price": 24.50,
  "description": "A useful desk lamp for a home office",
  "category": "home",
  "image": "https://example.test/lamp.png"
}
```

Example response (`201 Created`):

```json
{
  "id": 1,
  "title": "Desk lamp",
  "price": 24.50,
  "description": "A useful desk lamp for a home office",
  "category": "home",
  "image": "https://example.test/lamp.png"
}
```

The `Location` header points to `/api/products/1`.

### Pagination and sorting examples

`GET /api/products` accepts:

| Parameter | Default | Rules |
|---|---:|---|
| `page` | `0` | Zero-based; must be 0 or greater |
| `size` | `10` | Must be between 1 and 100 |
| `sortBy` | `id` | One of `id`, `title`, `price`, `description`, `category`, `image` |
| `direction` | `asc` | `asc` or `desc` |

Example:

```http
GET /api/products?page=0&size=5&sortBy=price&direction=asc
```

Example response:

```json
{
  "products": [],
  "pageNumber": 0,
  "pageSize": 5,
  "totalElements": 0,
  "totalPages": 0,
  "lastPage": true
}
```

### External FakeStore API

These routes retrieve data from `https://fakestoreapi.com`; they do not read or write local MySQL products.

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/fakestore/products` | Retrieve external products, including rating data |
| `GET` | `/api/fakestore/products/{id}` | Retrieve one external product |

An external product includes a nested rating object:

```json
{
  "id": 1,
  "title": "External product",
  "price": 12.50,
  "description": "Product description",
  "category": "electronics",
  "image": "https://example.test/product.png",
  "rating": {
    "rate": 4.2,
    "count": 10
  }
}
```

## Validation rules

The product request body is validated before service logic runs:

- `title`: required, nonblank, 3–100 characters
- `price`: required and greater than zero
- `description`: required, nonblank, 10–1000 characters
- `category`: required and nonblank
- `image`: optional
- Product IDs must be positive
- Pagination, sorting fields, and sorting directions are validated; page size cannot exceed 100

Invalid inputs return `400 Bad Request` with field-level messages.

## Exception handling

Errors use a consistent JSON response:

```json
{
  "timestamp": "2026-12-29T10:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Request validation failed",
  "path": "/api/products",
  "fieldErrors": [
    {
      "field": "title",
      "message": "Title must not be blank"
    }
  ]
}
```

The API uses `400` for invalid requests, `404` for missing local or external products, `500` for unexpected server errors, `502` for unavailable or invalid upstream responses, and `504` for upstream timeouts. Stack traces and exception internals are logged server-side and are not returned in error responses.

## Run automated tests

From the project root:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
mvn test
```

The unit and MVC tests use Mockito and mocked HTTP; they do not require a live MySQL server or live FakeStore API. A successful Maven test run does not verify your local database credentials or network connectivity.

## Postman testing instructions

1. Start MySQL and the application as described above.
2. In Postman, choose **Import** and select `postman\FakeStore.postman_collection.json`.
3. Keep the collection variable `baseUrl` as `http://localhost:8080`, or change it to your app URL.
4. Run the collection in order. The create request sets `productId`; update, delete, and not-found requests use that variable.
5. The collection includes CRUD, validation failures, malformed JSON, pagination, sorting, invalid parameters, and both external API requests.

The external API requests require an internet connection and can fail if the public FakeStore API is unavailable.

## GitHub submission instructions

The local `main` branch tracks the existing repository's `main` branch at:

<https://github.com/manasa-jonnalagadda/Fakestore_management_system_HCL>

The remote initially contained a short README. The local project has been connected to that branch; no project files have been pushed. Review the working tree, then commit and push when ready:

```powershell
git status
git add .gitignore README.md pom.xml src postman
git commit -m "Build FakeStore product management backend"
git push origin main
```

If GitHub requests authentication, use your configured Git Credential Manager or GitHub authentication. Do not use `git push --force`; the remote already has an initial commit.
