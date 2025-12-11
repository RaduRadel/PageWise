# PageWise

## Team
- BACCELA Radu-Costin  
- ȘTEFAN Mădălina-Eliana  

## Project Description
PageWise is an eLibrary management system designed to help readers and librarians manage books in an organized and efficient way.  
Readers can browse the catalog, borrow and return books, and keep track of due dates, while librarians can add, edit, or remove titles from the catalog and oversee borrowing activity.  

## Core Features

### 1. Book Catalog and Search
The catalog stores and displays all books available in the library.  
Users can search and filter by:
- Title, author, or genre  
- Availability  
- Sorting criteria such as alphabetical order or popularity  

The search logic uses interchangeable strategies for exact, partial, or keyword-based matches.

### 2. Borrowing and Returning System
Readers can borrow books directly from the catalog.  
Each borrowed book:
- Has a due date based on borrowing policies  
- Can be returned, updating its status automatically  
- Notifies other interested readers when it becomes available again  

This ensures accurate tracking of book circulation and availability.

### 3. Librarian Management
Librarians can:
- Add, edit, or remove books from the catalog  
- Manage stock and metadata  
- Monitor borrowing history and overdue titles  

Access control ensures that only librarians can modify catalog entries.

### 4. Notifications and Alerts
Readers receive notifications for:
- Upcoming due dates  
- Availability of reserved or previously unavailable books  

These are managed using an observer-based event notification system, which ensures that all subscribed users are updated automatically when relevant events occur.

## Design Patterns

### 1) Factory Method (Creational)
The system uses Factory Method to centralize how `Book` and `User` objects are created. Instead of instantiating them directly across the codebase (e.g., `new Book(...)`), a factory builds them with consistent defaults, validation, and unique IDs. This keeps creation logic in one place, reduces duplication, and allows new book or user types to be added without modifying code everywhere.  
**Why it fits PageWise:** PageWise manages multiple book and user types, and the Factory Method ensures consistent creation and easy extension.

---

### 2) Singleton (Creational)
The `Database` is implemented as a Singleton to ensure there is one—and only one—central store of all library data, including books, users, and borrowings. Any component that needs to access or update the catalog, borrowing records, or user registry calls `Database.getInstance()` to work with this shared resource. This prevents inconsistencies, because all changes are always reflected system-wide, and components do not need to manually coordinate shared objects or manage references.  
**Why it fits PageWise:** The database must remain fully consistent and accessible to all users and system modules, ensuring that everyone sees the same up-to-date information at all times.

---

### 3) Strategy (Behavioral)
Strategy is applied to searching and sorting the catalog. Readers may sort by title, author, or genre and search using exact, partial, or keyword matching. Each variant is implemented as a separate strategy that can be swapped at runtime, keeping the catalog logic clean. This is more maintainable and testable than scattering if/switch statements throughout services.  
**Why it fits PageWise:** Readers can choose different search and sort methods without changing the main catalog logic.

---

### 4) Observer (Behavioral)
Observer enables automatic notifications for events such as "book returned" or "due date approaching". Instead of directly calling every dependent component, the system publishes events that interested subscribers listen to. This decouples producers from consumers and is simpler to extend than manually updating all components whenever an event occurs.  
**Why it fits PageWise:** Readers receive timely updates automatically when relevant events occur, without tightly coupling components.
---

## Milestone 5: Message Queue Integration & CI/CD

### Message Queue Architecture (RabbitMQ)

PageWise uses **RabbitMQ** for asynchronous communication between the Borrowing Service and Catalog Service. When a book is borrowed or returned, an event is published to a message queue, and the Catalog Service consumes this event to update book availability.

```
┌─────────────────────┐     ┌─────────────────────┐     ┌─────────────────────┐
│  Borrowing Service  │────▶│      RabbitMQ       │────▶│   Catalog Service   │
│                     │     │                     │     │                     │
│  - borrowBook()     │     │  Exchange:          │     │  - EventListener    │
│  - returnBook()     │     │  pagewise.events    │     │  - applyDelta()     │
│  - EventPublisher   │     │                     │     │                     │
└─────────────────────┘     │  Queue:             │     └─────────────────────┘
                            │  book.availability  │
                            │  .queue             │
                            └─────────────────────┘
```

#### Benefits Demonstrated:
1. **Decoupling**: Services communicate via events, not direct HTTP calls
2. **Fault Tolerance**: If Catalog Service is temporarily down, messages are queued
3. **Scalability**: Multiple consumers can process events in parallel

#### Event Format:
```json
{
  "eventId": "uuid",
  "eventType": "BORROWED | RETURNED",
  "bookId": "BOOK001",
  "userId": "USER001",
  "borrowingRecordId": "BR001",
  "quantityDelta": -1,
  "occurredAt": "2025-12-11T10:00:00Z"
}
```

### CI/CD Pipeline (GitHub Actions)

The project includes a comprehensive CI/CD pipeline with 3 stages:

| Stage | Description |
|-------|-------------|
| **Test** | Runs unit tests for all 3 services |
| **Docker Build** | Builds Docker images for each service |
| **Integration Test** | Starts full stack with Docker Compose and validates health endpoints |

### Running the Project

```bash
# Start all services with Docker Compose
docker compose up --build

# Access services:
# - Catalog Service:   http://localhost:8081/api/catalog/books
# - User Service:      http://localhost:8082/api/users  
# - Borrowing Service: http://localhost:8083/api/borrowing/records
# - RabbitMQ Console:  http://localhost:15672 (pagewise/pagewise)
```

### Testing the Message Queue Flow

```bash
# 1. Check initial book availability
curl http://localhost:8081/api/catalog/books

# 2. Borrow a book (sends BORROWED event via RabbitMQ)
curl -X POST http://localhost:8083/api/borrowing/borrow \
  -H "Content-Type: application/json" \
  -d '{"userId": "USER001", "bookId": "BOOK001"}'

# 3. Verify availability decreased in catalog (processed from queue)
curl http://localhost:8081/api/catalog/books/BOOK001
```

### Project Structure

```
PageWise/
├── .github/workflows/ci.yml    # CI/CD Pipeline
├── docker-compose.yml          # Orchestration with RabbitMQ
├── catalog-service/
│   └── src/main/java/.../messaging/
│       ├── AvailabilityEvent.java
│       ├── AvailabilityEventListener.java  # Consumer
│       └── QueueConfig.java
├── borrowing-service/
│   └── src/main/java/.../messaging/
│       ├── AvailabilityEvent.java
│       ├── AvailabilityEventPublisher.java # Producer
│       └── QueueConfig.java
└── user-service/
```