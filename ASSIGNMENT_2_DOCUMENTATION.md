# Library Management System — Assignment 2 Documentation

## Event-Driven Service-Based Architecture with RabbitMQ

---

## Executive Summary

This document describes the evolution of the Library Management System from a simple layered MVC application (Assignment 1) into an **event-driven service-based architecture** (Assignment 2).

### Key Enhancements:
1. **Event-Driven Communication**: Domain events (Create, Update, Delete) published to RabbitMQ
2. **Notification Service**: Email notifications triggered by domain events
3. **Export Functionality**: Multi-format export (JSON, XML, CSV) using Strategy pattern
4. **Design Patterns**: Singleton, Observer, Strategy patterns implemented
5. **Role-Based Access Control**: Enhanced permission enforcement

---

## 1. Architecture Evolution

### 1.1 From Monolith to Service-Oriented (Single-Process)

**Assignment 1 - Layered MVC Architecture:**
```
┌─────────────────────────────────────┐
│        View Layer (Swing UI)        │
├─────────────────────────────────────┤
│       Controller Layer               │
├─────────────────────────────────────┤
│       Service Layer                  │
├─────────────────────────────────────┤
│      Repository Layer                │
├─────────────────────────────────────┤
│    Database (MySQL)                  │
└─────────────────────────────────────┘
```

**Assignment 2 - Event-Driven Service-Based Architecture:**
```
┌──────────────────────────────────────────────────────────────┐
│                    View Layer (Swing UI)                     │
├──────────────────────────────────────────────────────────────┤
│                 Controller Layer                              │
├──────────────────────────────────────────────────────────────┤
│  ┌─────────────────────────┐       ┌─────────────────────┐  │
│  │  Service Layer          │       │  Export Service     │  │
│  │ (Book, Loan, Member)    │       │ (Strategy Pattern)  │  │
│  └────────────┬────────────┘       └─────────────────────┘  │
│               │                                               │
│               │ Publishes Events                             │
│               │                                               │
│           ┌───▼───────────────────────┐                      │
│           │   Event Publisher         │                      │
│           │   (RabbitMQ)              │                      │
│           └───┬───────────────────────┘                      │
│               │                                               │
├───────────────┼───────────────────────────────────────────────┤
│  ┌────────────▼────────────┐                                 │
│  │ Notification Service    │                                 │
│  │ (Email Listener)        │                                 │
│  │ Consumes Events         │                                 │
│  └────────────┬────────────┘                                 │
│               │                                               │
│               ▼ Sends Emails via SMTP                        │
├──────────────────────────────────────────────────────────────┤
│  ┌──────────────────────┐         ┌──────────────────────┐   │
│  │  Database (MySQL)    │         │  Message Broker      │   │
│  │                      │         │  (RabbitMQ)          │   │
│  └──────────────────────┘         └──────────────────────┘   │
└──────────────────────────────────────────────────────────────┘
```

### 1.2 Benefits of This Architecture

| Aspect | Assignment 1 | Assignment 2 |
|--------|--------------|-------------|
| **Modularity** | Services tightly coupled | Services loosely coupled via events |
| **Scalability** | Monolith scaling | Each service scales independently |
| **Extensibility** | Adding listeners requires code changes | New listeners without code changes |
| **Testability** | Service + UI tests together | Services testable independently |
| **Notifications** | Manual implementation | Automatic event-driven notifications |
| **Data Export** | Limited support | Multi-format export (JSON/XML/CSV) |
| **Error Handling** | Synchronous failures | Asynchronous failure isolation |

---

## 2. Domain Events

### 2.1 Event Model

All domain events extend `DomainEvent` base class with:
- **eventId**: Unique UUID for tracing
- **timestamp**: LocalDateTime when event occurred
- **aggregateType**: Entity type ("Book", "Loan", "Member")
- **aggregateId**: Entity ID
- **eventType**: Operation type (CREATED, UPDATED, DELETED, ISSUED, RETURNED)

### 2.2 Event Types

#### Book Events
```java
// Emitted when a book is added to the catalog
BookCreatedEvent
├─ book: Book (complete entity)
├─ aggregateId: book.id
└─ eventType: "CREATED"

// Emitted when a book is updated
BookUpdatedEvent
├─ oldBook: Book (previous state)
├─ newBook: Book (new state)
└─ eventType: "UPDATED"

// Emitted when a book is deleted
BookDeletedEvent
├─ bookTitle: String
├─ deletedById: User ID (who deleted)
└─ eventType: "DELETED"
```

#### Loan Events
```java
// Emitted when a loan is issued
LoanIssuedEvent
├─ loan: Loan (with bookTitle, memberName)
└─ eventType: "ISSUED"

// Emitted when a loan is returned
LoanReturnedEvent
├─ loan: Loan (with returnDate set)
└─ eventType: "RETURNED"
```

#### Member Events
```java
// Emitted when a member is registered
MemberCreatedEvent
├─ member: Member (complete entity)
└─ eventType: "CREATED"
```

### 2.3 Event Publishing Flow

```
1. Service Operation
   ↓
2. Validate & Persist to Database
   ↓
3. Create Domain Event
   ↓
4. Publish to RabbitMQ via EventPublisher.publish()
   ↓
5. RabbitMQ routes to all subscribed listeners
   ↓
6. NotificationService consumes and processes
   ↓
7. Email sent via SMTP
```

---

## 3. Design Patterns Implemented

### 3.1 Singleton Pattern

**Implementation:** `DatabaseConnection`, `SessionContext`, `RabbitMQPublisher`

```java
// Ensures only one connection instance exists
public class RabbitMQPublisher implements EventPublisher {
    private static RabbitMQPublisher instance;
    
    public static synchronized RabbitMQPublisher getInstance() throws Exception {
        if (instance == null) {
            instance = new RabbitMQPublisher();
        }
        return instance;
    }
}
```

**Rationale:**
- Database connections are expensive resources
- Event publisher needs single point of message routing
- Session context needs single user state per application instance

### 3.2 Observer Pattern

**Implementation:** Event-driven communication via RabbitMQ

```
┌──────────────────┐
│  Subject         │ (Services publish events)
│ (BookService)    │
└────────┬─────────┘
         │ notifies via EventPublisher
         │
    ┌────▼──────────────────┐
    │  Event Publisher      │
    │  (RabbitMQPublisher)  │
    └────┬──────────────────┘
         │ routes to exchange
         │
    ┌────▼──────────────────────┐
    │  Message Broker            │
    │  (RabbitMQ)                │
    │  Exchange: fanout          │
    └────┬───────────────────────┘
         │
    ┌────▼──────────────────────┐
    │  Observers                 │
    │ (Notification Listeners)   │
    │ - EmailNotificationListener│
    │ - Other listeners...       │
    └────────────────────────────┘
```

**Rationale:**
- Services don't need to know about subscribers
- New subscribers (listeners) can be added without modifying services
- Event decoupling enables service independence

### 3.3 Strategy Pattern

**Implementation:** Export format selection

```java
// Strategy interface
public interface ExportStrategy<T> {
    String export(List<T> entities);
    String getFileExtension();
    String getMimeType();
}

// Concrete strategies
JsonExportStrategy   // Format: JSON array
XmlExportStrategy    // Format: XML document
CsvExportStrategy    // Format: CSV with headers

// Usage
ExportStrategy<Book> strategy = new JsonExportStrategy<>();
String json = ExportService.exportToFile(books, strategy, "books");
```

**Rationale:**
- Clients select export format at runtime
- Easy to add new formats without modifying existing code
- Each format encapsulated in separate class
- ExportService unaware of concrete format details

---

## 4. RabbitMQ Configuration

### 4.1 Infrastructure Setup

**Exchanges (fanout):**
- `library.book.events` - Routes book domain events
- `library.loan.events` - Routes loan domain events
- `library.member.events` - Routes member domain events

**Queues:**
- `library.notifications.book` - Book event notifications
- `library.notifications.loan` - Loan event notifications
- `library.notifications.member` - Member event notifications

**Bindings:**
- Each queue bound to corresponding exchange
- Fanout exchange routes all messages to all bound queues

### 4.2 Environment Variables (Placeholders)

```bash
# RabbitMQ Connection
export RABBITMQ_HOST=localhost              # default: localhost
export RABBITMQ_PORT=5672                   # default: 5672
export RABBITMQ_USER=guest                  # default: guest
export RABBITMQ_PASSWORD=guest              # default: guest
export RABBITMQ_VHOST=/                     # default: /

# Email/SMTP Configuration
export SMTP_HOST=smtp.gmail.com             # default: smtp.gmail.com
export SMTP_PORT=587                        # default: 587
export SMTP_USER=YOUR_EMAIL@gmail.com       # PLACEHOLDER
export SMTP_PASSWORD=YOUR_APP_PASSWORD      # PLACEHOLDER (app-specific password)
export NOTIFICATION_EMAIL_FROM=noreply@library.local  # PLACEHOLDER
```

### 4.3 Gmail Setup Example

```bash
# 1. Create Gmail app password:
#    https://myaccount.google.com/apppasswords
#    Select "Mail" and "Windows Computer"
#    Copy the 16-character password

# 2. Set environment variables:
export SMTP_HOST=smtp.gmail.com
export SMTP_PORT=587
export SMTP_USER=your-email@gmail.com
export SMTP_PASSWORD=xxxx xxxx xxxx xxxx  # 16-character app password
export NOTIFICATION_EMAIL_FROM=your-email@gmail.com

# 3. Start application
java -jar SD_Lab-1.0-SNAPSHOT.jar
```

### 4.4 Docker Setup (Optional)

```dockerfile
# In docker-compose.yml
version: '3.8'
services:
  rabbitmq:
    image: rabbitmq:3.12-management
    ports:
      - "5672:5672"
      - "15672:15672"  # Management UI
    environment:
      RABBITMQ_DEFAULT_USER: guest
      RABBITMQ_DEFAULT_PASS: guest
    volumes:
      - rabbitmq_data:/var/lib/rabbitmq

  mysql:
    image: mysql:8
    ports:
      - "3306:3306"
    environment:
      MYSQL_ROOT_PASSWORD: root
    volumes:
      - mysql_data:/var/lib/mysql

volumes:
  rabbitmq_data:
  mysql_data:
```

---

## 5. Event Flow Examples

### 5.1 Add Book Flow

```
1. User clicks "Add Book" in UI
   ↓
2. BookController.addBook() called
   - Checks: requireRole(LIBRARIAN, ADMINISTRATOR)
   ↓
3. BookService.addBook(book) called
   - Validates: title, author, totalCopies not empty/negative
   - Sets: availableCopies = totalCopies
   - Persists to database via BookRepository.save()
   ↓
4. BookCreatedEvent created
   - eventId: UUID.randomUUID()
   - timestamp: LocalDateTime.now()
   - aggregateType: "Book"
   - eventType: "CREATED"
   - book: the persisted book
   ↓
5. EventPublisher.publish(bookCreatedEvent)
   - Serializes event to JSON
   - Publishes to "library.book.events" exchange
   ↓
6. RabbitMQ routes to all bound queues
   - "library.notifications.book" receives message
   ↓
7. EmailNotificationListener consumes message
   - Parses JSON event
   - Extracts current user's email from SessionContext
   - Determines message type: BookCreatedEvent → "New Book Added to Catalog"
   ↓
8. EmailSender.sendEmail() called
   - Connects to SMTP server (Gmail, etc.)
   - Sends email to user
   - Logs: "[INFO] Email sent to: admin@library.local | Subject: New Book Added"
```

### 5.2 Issue Loan Flow

```
1. User clicks "Issue Loan" in UI
   ↓
2. LoanController.issueLoan() called
   - Checks: requireRole(LIBRARIAN, ADMINISTRATOR)
   ↓
3. LoanService.issueLoan() called
   - Validates: book exists, copies available, due date valid
   - Creates Loan entity with status: ACTIVE
   - Persists via LoanRepository.save()
   - Updates Book.availableCopies -= 1
   ↓
4. LoanIssuedEvent created
   - loan: the persisted loan
   - eventType: "ISSUED"
   ↓
5. EventPublisher.publish(loanIssuedEvent)
   - Publishes to "library.loan.events" exchange
   ↓
6. EmailNotificationListener consumes
   - Sends: "Loan Confirmation - Your book loan has been issued"
```

### 5.3 Return Book Flow

```
1. User clicks "Return Book" in UI
   ↓
2. LoanController.returnBook() called
   - Checks: requireRole(LIBRARIAN, ADMINISTRATOR)
   ↓
3. LoanService.returnBook() called
   - Validates: loan not already returned
   - Sets: returnDate = LocalDate.now(), status = RETURNED
   - Persists via LoanRepository.update()
   - Updates Book.availableCopies += 1
   ↓
4. LoanReturnedEvent created
   - loan: the updated loan
   - eventType: "RETURNED"
   ↓
5. EventPublisher.publish(loanReturnedEvent)
   - Publishes to "library.loan.events" exchange
   ↓
6. EmailNotificationListener consumes
   - Sends: "Return Confirmation - Your book return has been confirmed"
```

---

## 6. Export Service

### 6.1 Export Strategy Pattern

Three concrete strategies implement `ExportStrategy<T>`:

#### JSON Export
```java
// Implementation: JsonExportStrategy
List<Book> books = [...];
ExportStrategy<Book> strategy = new JsonExportStrategy<>();
String json = strategy.export(books);

// Output:
[
  {
    "id": 1,
    "title": "The Hobbit",
    "author": "J.R.R. Tolkien",
    ...
  },
  ...
]
```

#### XML Export
```java
// Implementation: XmlExportStrategy
ExportStrategy<Book> strategy = new XmlExportStrategy<>();
String xml = strategy.export(books);

// Output:
<items>
  <Book>
    <id>1</id>
    <title>The Hobbit</title>
    <author>J.R.R. Tolkien</author>
    ...
  </Book>
  ...
</items>
```

#### CSV Export
```java
// Implementation: CsvExportStrategy
ExportStrategy<Book> strategy = new CsvExportStrategy<>();
String csv = strategy.export(books);

// Output:
id,title,author,isbn,genre,publishedDate,availableCopies,totalCopies
1,The Hobbit,J.R.R. Tolkien,9780261102217,Fantasy,1937-09-21,2,5
...
```

### 6.2 Export Methods in Controllers

#### BookController
```java
// Export all books as JSON
String filePath = bookController.exportBooksAsJson("", "", true);

// Export filtered books as XML
String filePath = bookController.exportBooksAsXml("Tolkien", "author", true);

// Export sorted books as CSV
String filePath = bookController.exportBooksAsCsv("", "title", true);
```

#### LoanController
```java
// Export all loans as JSON
String filePath = loanController.exportLoansAsJson("ALL");

// Export active loans as XML
String filePath = loanController.exportLoansAsXml("ACTIVE");

// Export overdue loans as CSV
String filePath = loanController.exportLoansAsCsv("OVERDUE");
```

#### MemberController
```java
// Export all members as JSON
String filePath = memberController.exportMembersAsJson("");

// Export filtered members as XML
String filePath = memberController.exportMembersAsXml("Andrei");

// Export sorted members as CSV
String filePath = memberController.exportMembersAsCsv("");
```

### 6.3 Export File Storage

**Location:** `java.io.tmpdir/library_exports/`

**Filename Pattern:** `{entity}_{timestamp}.{extension}`

**Examples:**
- `books_export_20260528_143022.json`
- `loans_export_20260528_143023.xml`
- `members_export_20260528_143024.csv`

---

## 7. Notification Service

### 7.1 Email Notification Listener

**Class:** `EmailNotificationListener implements NotificationService`

**Lifecycle:**
1. `startListening()` - Called in `Main.main()`
   - Initializes RabbitMQ connection
   - Declares exchanges and queues
   - Registers event consumers
   - Runs in background thread

2. `stopListening()` - Called on application shutdown
   - Closes RabbitMQ channel and connection
   - Stops listener thread

### 7.2 Supported Event Notifications

| Event | Subject | Recipient | Body |
|-------|---------|-----------|------|
| BookCreatedEvent | New Book Added to Catalog | Current User | Book details from event |
| BookUpdatedEvent | Book Updated | Current User | Old vs new field comparison |
| BookDeletedEvent | Book Deleted | Current User | Book title and deletion timestamp |
| LoanIssuedEvent | Loan Confirmation | Current User | Loan details (book, member, due date) |
| LoanReturnedEvent | Return Confirmation | Current User | Loan details with return date |
| MemberCreatedEvent | Welcome to the Library! | Member email | Member registration details |

### 7.3 Email Configuration

**Current Implementation:** Placeholder-based

```java
// EmailSender checks for placeholders
if (SMTP_USER.equals("PLACEHOLDER_SMTP_USER")) {
    System.out.println("[WARN] Email placeholders not configured. Skipping email send...");
    return;
}
```

**To Enable Email:**
1. Set SMTP environment variables (see Section 4.2)
2. Restart application
3. All subsequent events will trigger real emails

---

## 8. Role-Based Access Control (RBAC)

### 8.1 Roles and Permissions

| Role | Browse Books | Manage Books | Manage Members | Manage Loans | Manage Users | Delete | Export |
|------|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| **VISITOR** | ✓ | ✗ | ✗ | ✗ | ✗ | ✗ | ✗ |
| **LIBRARIAN** | ✓ | ✓ | ✓ | ✓ | ✗ | ✗ | ✓ |
| **ADMINISTRATOR** | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ |

### 8.2 Implementation

All controllers implement `requireRole()` method:

```java
private void requireRole(Role... roles) {
    Role current = SessionContext.getInstance().getCurrentUser() != null
            ? SessionContext.getInstance().getCurrentUser().getRole()
            : null;
    for (Role r : roles) {
        if (r == current) return;
    }
    throw new SecurityException("Access denied: insufficient permissions.");
}
```

**Usage in Operations:**
```java
public void addBook(Book book) {
    requireRole(Role.LIBRARIAN, Role.ADMINISTRATOR);  // Allows 2 roles
    bookService.addBook(book);
}

public void deleteBook(int id) {
    requireRole(Role.ADMINISTRATOR);                   // Only admin
    bookService.deleteBook(id);
}

public List<Book> getBooks(String keyword, String sortColumn, boolean ascending) {
    // No requireRole check - all roles can browse
    return bookService.searchBooks(keyword, sortColumn, ascending);
}
```

---

## 9. Integration with Main.java

### 9.1 Startup Sequence

```
1. SchemaInitializer.initialize()
   → Create database schema if not exists
   → Seed initial data (admin user, books, members)

2. SwaggerUiServer.start()
   → Start REST API documentation server on localhost:7070

3. RabbitMQConfig.initialize()
   → Initialize RabbitMQ infrastructure
   → Declare exchanges: book, loan, member events
   → Declare queues: notification queues
   → Bind queues to exchanges
   → Handle connection errors gracefully

4. RabbitMQPublisher.getInstance()
   → Create event publisher (Singleton)
   → Ready to publish events

5. Initialize Repositories
   → BookRepositoryImpl
   → UserRepositoryImpl
   → MemberRepositoryImpl
   → LoanRepositoryImpl

6. Initialize Services with EventPublisher
   → BookServiceImpl(bookRepo, eventPublisher)
   → MemberServiceImpl(memberRepo, eventPublisher)
   → LoanServiceImpl(loanRepo, bookRepo, eventPublisher)
   → UserServiceImpl(userRepo)  [No events for users]

7. Initialize NotificationService
   → EmailNotificationListener.startListening()
   → Starts background thread
   → Registers event consumers

8. Initialize Controllers
   → Pass services to controllers

9. Register Shutdown Hook
   → Cleanup: stop notification listener, close event publisher

10. Display Login Screen
    → SwingUtilities.invokeLater(Main::showLogin)
```

### 9.2 Shutdown Sequence

```
1. User closes application window
   ↓
2. Runtime shutdown hook triggered
   → Main.shutdown() called
   ↓
3. NotificationService.stopListening()
   → Close RabbitMQ channel
   → Close RabbitMQ connection
   → Join listener thread
   ↓
4. EventPublisher.close()
   → Close RabbitMQ channel
   → Close RabbitMQ connection
   ↓
5. Application exits cleanly
```

---

## 10. Dependencies Added (pom.xml)

```xml
<!-- RabbitMQ Client -->
<dependency>
    <groupId>com.rabbitmq</groupId>
    <artifactId>amqp-client</artifactId>
    <version>5.20.0</version>
</dependency>

<!-- Jackson (JSON/XML serialization) -->
<dependency>
    <groupId>com.fasterxml.jackson.core</groupId>
    <artifactId>jackson-databind</artifactId>
    <version>2.16.1</version>
</dependency>
<dependency>
    <groupId>com.fasterxml.jackson.dataformat</groupId>
    <artifactId>jackson-dataformat-xml</artifactId>
    <version>2.16.1</version>
</dependency>

<!-- Apache Commons CSV -->
<dependency>
    <groupId>org.apache.commons</groupId>
    <artifactId>commons-csv</artifactId>
    <version>1.10.0</version>
</dependency>

<!-- Jakarta Mail (SMTP email sending) -->
<dependency>
    <groupId>com.sun.mail</groupId>
    <artifactId>jakarta.mail</artifactId>
    <version>2.0.1</version>
</dependency>
```

---

## 11. File Structure Changes

```
src/main/java/org/example/
├── Main.java (Updated: RabbitMQ initialization)
├── controller/
│   ├── BookController.java (Enhanced: export methods)
│   ├── LoanController.java (Enhanced: export methods)
│   ├── MemberController.java (Enhanced: export methods)
│   └── ...
├── model/
│   ├── event/
│   │   ├── DomainEvent.java (NEW: Base event class)
│   │   ├── BookCreatedEvent.java (NEW)
│   │   ├── BookUpdatedEvent.java (NEW)
│   │   ├── BookDeletedEvent.java (NEW)
│   │   ├── LoanIssuedEvent.java (NEW)
│   │   ├── LoanReturnedEvent.java (NEW)
│   │   ├── MemberCreatedEvent.java (NEW)
│   │   ├── EventPublisher.java (NEW: Interface)
│   │   └── RabbitMQPublisher.java (NEW: Implementation)
│   ├── config/
│   │   └── RabbitMQConfig.java (NEW: Infrastructure setup)
│   ├── service/
│   │   ├── NotificationService.java (NEW: Interface)
│   │   ├── ExportService.java (NEW: Generic export)
│   │   ├── export/
│   │   │   ├── ExportStrategy.java (NEW: Strategy interface)
│   │   │   ├── JsonExportStrategy.java (NEW)
│   │   │   ├── XmlExportStrategy.java (NEW)
│   │   │   └── CsvExportStrategy.java (NEW)
│   │   └── impl/
│   │       ├── BookServiceImpl.java (Updated: emit events)
│   │       ├── LoanServiceImpl.java (Updated: emit events)
│   │       ├── MemberServiceImpl.java (Updated: emit events)
│   │       ├── EmailNotificationListener.java (NEW)
│   │       └── ...
│   └── util/
│       ├── EmailSender.java (NEW: SMTP email sending)
│       └── ...
```

---

## 12. Testing the Event System

### 12.1 Manual Testing Checklist

**Setup:**
- [ ] Install RabbitMQ locally or via Docker
- [ ] Start application with environment variables set
- [ ] Verify RabbitMQ connection successful
- [ ] Verify NotificationListener started

**BookCreatedEvent:**
- [ ] Login as Librarian
- [ ] Add new book
- [ ] Verify BookCreatedEvent published to console
- [ ] Check /tmp/library_exports for exports (if method called)

**LoanIssuedEvent:**
- [ ] Login as Librarian
- [ ] Issue a loan
- [ ] Verify LoanIssuedEvent published to console

**Export Functionality:**
- [ ] Login as Librarian
- [ ] Export books as JSON/XML/CSV
- [ ] Verify files created in /tmp/library_exports
- [ ] Verify file content format (JSON/XML/CSV)

**Permission Enforcement:**
- [ ] Login as VISITOR
- [ ] Attempt to export books → SecurityException
- [ ] Attempt to delete book → SecurityException
- [ ] Logout and browse books → Success

### 12.2 Console Output Expectations

```
[INFO] RabbitMQ infrastructure initialized successfully
[INFO] Event Publisher initialized
[INFO] Email Notification Listener started
[INFO] All event listeners registered with RabbitMQ
[EVENT] Published: CREATED - Book
[EVENT] Published: ISSUED - Loan
[EVENT] Published: RETURNED - Loan
[INFO] Email sent to: admin@library.local | Subject: New Book Added to Catalog
[INFO] Export successful: /tmp/library_exports/books_export_20260528_143022.json
[INFO] Shutting down application...
[INFO] Shutdown complete
```

---

## 13. Future Enhancements

### 13.1 Event Persistence (Event Sourcing)
- Store all events in database for audit trail
- Replay events to reconstruct entity state
- Implement event store table with event log

### 13.2 Multiple Notification Channels
- SMS notifications via Twilio
- Push notifications via FCM
- Slack webhook notifications
- In-app notifications stored in database

### 13.3 Microservices Decomposition
- Extract NotificationService to separate service
- Extract ExportService to separate service
- Use REST API or gRPC for inter-service communication
- Independent deployment and scaling

### 13.4 Advanced Export Features
- Scheduled exports (daily reports)
- Export with aggregations/statistics
- PDF export format
- Email export directly as attachment

### 13.5 Event Filtering and Transformation
- Event filtering rules (only notify on certain changes)
- Event transformation pipelines
- Event aggregation and batching
- Dead-letter queue for failed notifications

---

## References

1. RabbitMQ: https://www.rabbitmq.com/
2. Jackson: https://github.com/FasterXML/jackson
3. Design Patterns: https://refactoring.guru/design-patterns
4. Event-Driven Architecture: https://martinfowler.com/articles/201701-event-driven.html
