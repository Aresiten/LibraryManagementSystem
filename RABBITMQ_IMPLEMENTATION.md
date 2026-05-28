# RabbitMQ Implementation Summary

## Overview
RabbitMQ is used exclusively for **event-driven communication** in this project. It enables loose coupling between services through asynchronous message passing.

---

## What Parts of the Project Use RabbitMQ?

### 1. **Event Publication (Services Layer)**

When domain operations occur, services publish events to RabbitMQ:

#### BookServiceImpl - Book Events
```java
public void addBook(Book book) {
    // ... persist to database ...
    bookRepository.save(book);
    
    // ← PUBLISHES TO RABBITMQ
    if (eventPublisher != null) {
        DomainEvent event = new BookCreatedEvent(book);
        eventPublisher.publish(event);  // Sends to RabbitMQ
    }
}

public void updateBook(Book book) {
    Book oldBook = bookRepository.findById(book.getId());
    bookRepository.update(book);
    
    // ← PUBLISHES TO RABBITMQ
    if (eventPublisher != null) {
        DomainEvent event = new BookUpdatedEvent(oldBook, book);
        eventPublisher.publish(event);  // Sends to RabbitMQ
    }
}

public void deleteBook(int id) {
    Book deletedBook = bookRepository.findById(id);
    bookRepository.delete(id);
    
    // ← PUBLISHES TO RABBITMQ
    if (eventPublisher != null) {
        DomainEvent event = new BookDeletedEvent(id, deletedBook.getTitle(), deletedById);
        eventPublisher.publish(event);  // Sends to RabbitMQ
    }
}
```

**Events Published by BookService:**
- `BookCreatedEvent` → when a new book is added
- `BookUpdatedEvent` → when a book is edited
- `BookDeletedEvent` → when a book is deleted

#### LoanServiceImpl - Loan Events
```java
public void issueLoan(int bookId, int memberId, LocalDate dueDate) {
    // ... validate and persist loan ...
    loanRepository.save(loan);
    bookRepository.update(book);
    
    // ← PUBLISHES TO RABBITMQ
    if (eventPublisher != null) {
        DomainEvent event = new LoanIssuedEvent(loan);
        eventPublisher.publish(event);  // Sends to RabbitMQ
    }
}

public void returnBook(int loanId) {
    // ... update loan status ...
    loanRepository.update(loan);
    bookRepository.update(book);
    
    // ← PUBLISHES TO RABBITMQ
    if (eventPublisher != null) {
        DomainEvent event = new LoanReturnedEvent(loan);
        eventPublisher.publish(event);  // Sends to RabbitMQ
    }
}
```

**Events Published by LoanService:**
- `LoanIssuedEvent` → when a book is loaned to a member
- `LoanReturnedEvent` → when a book is returned

#### MemberServiceImpl - Member Events
```java
public void addMember(Member member) {
    // ... validate and persist member ...
    memberRepository.save(member);
    
    // ← PUBLISHES TO RABBITMQ
    if (eventPublisher != null) {
        DomainEvent event = new MemberCreatedEvent(member);
        eventPublisher.publish(event);  // Sends to RabbitMQ
    }
}
```

**Events Published by MemberService:**
- `MemberCreatedEvent` → when a new member registers

---

### 2. **RabbitMQ Infrastructure Setup**

#### RabbitMQConfig.initialize()
Called once at application startup to set up:

```java
// Exchanges (fanout type - broadcast to all listeners)
"library.book.events"    ← receives BookCreatedEvent, BookUpdatedEvent, BookDeletedEvent
"library.loan.events"    ← receives LoanIssuedEvent, LoanReturnedEvent
"library.member.events"  ← receives MemberCreatedEvent

// Queues (notification listeners subscribe to these)
"library.notifications.book"    ← bound to library.book.events
"library.notifications.loan"    ← bound to library.loan.events
"library.notifications.member"  ← bound to library.member.events
```

**Flow:**
```
Service publishes event
    ↓
Event → RabbitMQ Exchange (fanout)
    ↓
Exchange routes to all bound queues
    ↓
Listener consumes from queue
    ↓
Listener processes event
```

---

### 3. **Event Publisher (RabbitMQPublisher)**

**Singleton implementation** that publishes events to RabbitMQ:

```java
public class RabbitMQPublisher implements EventPublisher {
    private static RabbitMQPublisher instance;
    private final Connection connection;  // ← RabbitMQ connection
    private final Channel channel;         // ← RabbitMQ channel
    
    public void publish(DomainEvent event) {
        String eventJson = objectMapper.writeValueAsString(event);
        String exchange = getExchangeForEvent(event);
        
        // Send to RabbitMQ
        channel.basicPublish(exchange, "", null, eventJson.getBytes("UTF-8"));
    }
}
```

**Environment Variables for Configuration:**
```bash
RABBITMQ_HOST=localhost
RABBITMQ_PORT=5672
RABBITMQ_USER=guest
RABBITMQ_PASSWORD=guest
RABBITMQ_VHOST=/
```

---

### 4. **Event Consumption (EmailNotificationListener)**

**Subscribes to RabbitMQ queues** and processes events:

```java
public class EmailNotificationListener implements NotificationService {
    
    @Override
    public void startListening() {
        // Connect to RabbitMQ
        Channel channel = connection.createChannel();
        
        // Listen to book events queue
        channel.basicConsume("library.notifications.book", false, (consumerTag, delivery) -> {
            String message = new String(delivery.getBody(), "UTF-8");
            handleBookEvent(message);  // ← Process event
            channel.basicAck(delivery.getEnvelope().getDeliveryTag(), false);
        }, consumerTag -> {});
        
        // Listen to loan events queue
        channel.basicConsume("library.notifications.loan", false, (consumerTag, delivery) -> {
            String message = new String(delivery.getBody(), "UTF-8");
            handleLoanEvent(message);  // ← Process event
            channel.basicAck(delivery.getEnvelope().getDeliveryTag(), false);
        }, consumerTag -> {});
        
        // Listen to member events queue
        channel.basicConsume("library.notifications.member", false, (consumerTag, delivery) -> {
            String message = new String(delivery.getBody(), "UTF-8");
            handleMemberEvent(message);  // ← Process event
            channel.basicAck(delivery.getEnvelope().getDeliveryTag(), false);
        }, consumerTag -> {});
    }
}
```

**What it does with events:**
```java
private void handleBookEvent(String message) {
    if (message.contains("\"eventType\":\"CREATED\"")) {
        EmailSender.sendEmail(email, "New Book Added to Catalog", details);
    } else if (message.contains("\"eventType\":\"UPDATED\"")) {
        EmailSender.sendEmail(email, "Book Updated", details);
    } else if (message.contains("\"eventType\":\"DELETED\"")) {
        EmailSender.sendEmail(email, "Book Deleted", details);
    }
}
```

---

## Complete Event Flow Example

### Scenario: User adds a new book

```
1. User clicks "Add Book" in UI
   ↓
2. BookController.addBook() → requireRole checks LIBRARIAN/ADMIN
   ↓
3. BookService.addBook()
   ├─ Validates input
   ├─ bookRepository.save(book)  [Stored in MySQL]
   └─ eventPublisher.publish(BookCreatedEvent)  [← SENDS TO RABBITMQ]
   ↓
4. RabbitMQPublisher.publish()
   ├─ Serializes BookCreatedEvent to JSON
   └─ channel.basicPublish("library.book.events", "", null, eventJson.getBytes())
   ↓
5. RabbitMQ receives message
   └─ Routes to "library.notifications.book" queue (fanout)
   ↓
6. EmailNotificationListener consumes from queue
   ├─ Parses JSON event
   ├─ Recognizes: "eventType":"CREATED"
   └─ Calls handleBookEvent()
   ↓
7. handleBookEvent() sends email
   └─ EmailSender.sendEmail(admin@library.local, "New Book Added", "The Hobbit...")
   ↓
8. SMTP sends email to user
   └─ Email arrives in inbox ✓
```

---

## What Parts DON'T Use RabbitMQ?

- **Database operations** → Direct JDBC to MySQL (BookRepository, etc.)
- **UI/Controllers** → Direct calls to services
- **Export functionality** → File I/O to local filesystem
- **Authentication** → Direct password verification with BCrypt
- **Role-based access control** → In-memory SessionContext
- **User management** → Direct database operations

---

## RabbitMQ Benefits in This Project

| Aspect | Without RabbitMQ | With RabbitMQ |
|--------|-----------------|---------------|
| **Coupling** | Services tightly coupled | Loosely coupled via events |
| **Adding Listeners** | Modify service code | Just add new listener |
| **Scalability** | Synchronous bottleneck | Asynchronous scaling |
| **Failures** | One failure breaks all | Failures isolated per listener |
| **Testing** | Complex mocking needed | Can test publishers independently |
| **Notifications** | Manual in services | Automatic event-driven |

---

## Configuration & Placeholders

All RabbitMQ configuration uses **environment variables with placeholders**:

```bash
# Default values (in code)
RABBITMQ_HOST=localhost
RABBITMQ_PORT=5672
RABBITMQ_USER=guest
RABBITMQ_PASSWORD=guest
RABBITMQ_VHOST=/

# To use custom RabbitMQ server:
export RABBITMQ_HOST=rabbitmq.company.com
export RABBITMQ_PORT=5672
export RABBITMQ_USER=myuser
export RABBITMQ_PASSWORD=mypassword
export RABBITMQ_VHOST=/myapp

java -jar SD_Lab-1.0-SNAPSHOT.jar
```

If RabbitMQ is not available, the application continues gracefully:
```
[WARN] Could not initialize RabbitMQ Publisher: Connection refused
[WARN] Continuing without event publishing
```

---

## File Structure - RabbitMQ Related

```
src/main/java/org/example/
├── model/
│   ├── event/
│   │   ├── DomainEvent.java           ← Base event class
│   │   ├── BookCreatedEvent.java
│   │   ├── BookUpdatedEvent.java
│   │   ├── BookDeletedEvent.java
│   │   ├── LoanIssuedEvent.java
│   │   ├── LoanReturnedEvent.java
│   │   ├── MemberCreatedEvent.java
│   │   ├── EventPublisher.java        ← Publisher interface
│   │   └── RabbitMQPublisher.java     ← RabbitMQ implementation
│   ├── config/
│   │   └── RabbitMQConfig.java        ← Infrastructure setup
│   └── service/
│       └── impl/
│           └── EmailNotificationListener.java  ← Event consumer
├── Main.java                          ← Initializes RabbitMQ at startup
```

---

## Summary

**RabbitMQ is used for:**
- ✅ Publishing domain events (Book, Loan, Member operations)
- ✅ Routing events to interested listeners
- ✅ Triggering email notifications
- ✅ Decoupling services from notification logic

**RabbitMQ is NOT used for:**
- ❌ Database operations (MySQL JDBC)
- ❌ UI interactions
- ❌ File exports (local filesystem)
- ❌ Authentication (in-memory)
- ❌ Data storage (events are transient, not persisted)

