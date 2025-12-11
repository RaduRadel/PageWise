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
The `Database` is implemented as a Singleton to ensure there is one, and only one, central store of all library data, including books, users, and borrowings. Any component that needs to access or update the catalog, borrowing records, or user registry calls `Database.getInstance()` to work with this shared resource. This prevents inconsistencies, because all changes are always reflected system-wide, and components do not need to manually coordinate shared objects or manage references.  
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

## Milestone 5: Message Queue & CI/CD

### What We Implemented

For this milestone, we added two main features: a message queue system using RabbitMQ, and an automated CI/CD pipeline using GitHub Actions.

### Message Queue with RabbitMQ

Previously, when a user borrowed or returned a book, the Borrowing Service would directly call the Catalog Service via REST to update the book's availability. This worked, but it meant the services were tightly coupled - if the Catalog Service was slow or temporarily unavailable, the borrowing operation would fail.

We replaced this with asynchronous messaging using RabbitMQ. Now, when someone borrows a book:
1. The Borrowing Service saves the borrowing record
2. It publishes an event to RabbitMQ (instead of calling Catalog directly)
3. The Catalog Service listens to the queue and updates availability when it receives the event

This approach has several advantages:
- The services are decoupled - they don't need to know about each other directly
- If Catalog Service is temporarily down, messages wait in the queue and get processed when it comes back
- The borrowing operation completes faster since we don't wait for the availability update

The event contains information like the book ID, user ID, and whether it was a borrow (-1 copy) or return (+1 copy).

### CI/CD Pipeline

We also set up a GitHub Actions workflow that runs automatically whenever we push code. It has three stages:
1. **Test** - runs all unit tests for the three services
2. **Build** - compiles the code and builds Docker images
3. **Integration Test** - starts up the full system with Docker Compose and checks that all services respond correctly

This helps catch bugs early and ensures that broken code doesn't get merged.

### How to Run

```bash
# Start everything with Docker Compose
docker compose up --build
```
Services will be available at:
- Catalog: http://localhost:8081/api/catalog/books
- Users: http://localhost:8082/api/users
- Borrowing: http://localhost:8083/api/borrowing/records
- RabbitMQ: http://localhost:15672 (login: pagewise / pagewise)
