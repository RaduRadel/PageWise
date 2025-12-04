# PageWise - Milestone 4: Microservices Architecture

## Team
- BACCELA Radu-Costin  
- ȘTEFAN Mădălina-Eliana

## Overview

This milestone implements PageWise as a microservices architecture with three independent services:
1. **Catalog Service** - Manages books, search, and sorting operations
2. **User Service** - Manages users and authentication
3. **Borrowing Service** - Manages borrowing and returning operations with inter-service communication

## Architecture

### Services

#### 1. Catalog Service (Port 8081)
- **Responsibility**: Book catalog management, search, and sorting
- **Endpoints**: 
  - `GET /api/catalog/books` - Get all books (with optional sorting)
  - `GET /api/catalog/books/{id}` - Get book by ID
  - `POST /api/catalog/books` - Create book
  - `PUT /api/catalog/books/{id}` - Update book
  - `DELETE /api/catalog/books/{id}` - Delete book
  - `GET /api/catalog/books/search?query=...` - Search books
  - `GET /api/catalog/books/available` - Get available books
  - `GET /api/catalog/books/genre/{genre}` - Get books by genre
  - `GET /api/catalog/books/author/{author}` - Get books by author
  - `PUT /api/catalog/books/{id}/availability` - Update book availability

#### 2. User Service (Port 8082)
- **Responsibility**: User management and validation
- **Endpoints**:
  - `GET /api/users` - Get all users
  - `GET /api/users/{id}` - Get user by ID
  - `GET /api/users/email/{email}` - Get user by email
  - `POST /api/users` - Create user
  - `PUT /api/users/{id}` - Update user
  - `DELETE /api/users/{id}` - Delete user
  - `GET /api/users/type/{type}` - Get users by type (READER/LIBRARIAN)
  - `GET /api/users/active` - Get active users
  - `GET /api/users/{id}/validate` - Validate user
  - `GET /api/users/{id}/is-librarian` - Check if user is librarian

#### 3. Borrowing Service (Port 8083)
- **Responsibility**: Borrowing and returning operations
- **Inter-Service Communication**: 
  - Calls Catalog Service to validate books and update availability
  - Calls User Service to validate users
- **Endpoints**:
  - `GET /api/borrowing/records` - Get all borrowing records
  - `GET /api/borrowing/records/{id}` - Get borrowing record by ID
  - `POST /api/borrowing/borrow` - Borrow a book (requires userId and bookId)
  - `POST /api/borrowing/return/{id}` - Return a book
  - `GET /api/borrowing/records/user/{userId}` - Get records by user
  - `GET /api/borrowing/records/book/{bookId}` - Get records by book
  - `GET /api/borrowing/records/overdue` - Get overdue records
  - `GET /api/borrowing/records/status/{status}` - Get records by status

### Inter-Service Communication

The Borrowing Service communicates with other services using REST APIs via Spring WebClient:
- **Catalog Service Client**: Validates book existence, checks availability, and updates book availability after borrow/return operations
- **User Service Client**: Validates user existence and active status before allowing borrow operations

## Prerequisites

- **Docker** (version 20.10 or higher)
- **Docker Compose** (version 2.0 or higher)
- **Java 17** (for local development, optional)
- **Maven 3.9+** (for local development, optional)

## Quick Start with Docker

### Step 1: Clone and Navigate

```bash
cd PageWise
```

### Step 2: Build and Run with Docker Compose

```bash
docker-compose up --build
```

This command will:
1. Build Docker images for all three services
2. Start all services in the correct order (catalog and user services first, then borrowing service)
3. Set up networking between services
4. Expose services on ports 8081, 8082, and 8083

### Step 3: Verify Services are Running

Check service health:

```bash
# Catalog Service
curl http://localhost:8081/actuator/health

# User Service
curl http://localhost:8082/actuator/health

# Borrowing Service
curl http://localhost:8083/actuator/health
```

Or visit in browser:
- Catalog Service: http://localhost:8081/actuator/health
- User Service: http://localhost:8082/actuator/health
- Borrowing Service: http://localhost:8083/actuator/health

### Step 4: Stop Services

```bash
docker-compose down
```

To also remove volumes (clears database data):

```bash
docker-compose down -v
```

## Database

Each service uses an in-memory H2 database:
- **Catalog Service**: `jdbc:h2:mem:catalogdb`
- **User Service**: `jdbc:h2:mem:userdb`
- **Borrowing Service**: `jdbc:h2:mem:borrowingdb`

### Accessing H2 Console

When running locally, access H2 console at:
- Catalog Service: http://localhost:8081/h2-console
  - JDBC URL: `jdbc:h2:mem:catalogdb`
  - Username: `sa`
  - Password: (empty)
- User Service: http://localhost:8082/h2-console
  - JDBC URL: `jdbc:h2:mem:userdb`
- Borrowing Service: http://localhost:8083/h2-console
  - JDBC URL: `jdbc:h2:mem:borrowingdb`

**Note**: H2 console is disabled in Docker containers for security.