# Library Management System - Assignment 2 Setup Guide

## Quick Start

### Prerequisites
- Java 20+
- Maven 3.6+
- MySQL 8+
- RabbitMQ 3.12+ (optional, for event-driven features)

### 1. Database Setup

```bash
# Create database
mysql -u root -p
CREATE DATABASE library_db;
EXIT;

# Application auto-initializes schema on first run
```

### 2. RabbitMQ Setup (Optional - Required for Email Notifications)

**Option A: Docker (Recommended)**
```bash
docker run -d \
  --name rabbitmq \
  -p 5672:5672 \
  -p 15672:15672 \
  rabbitmq:3.12-management

# Management UI: http://localhost:15672 (guest/guest)
```

**Option B: Local Installation**
```bash
# macOS
brew install rabbitmq

# Linux (Ubuntu/Debian)
sudo apt-get install rabbitmq-server

# Start service
rabbitmq-server
```

### 3. Build Application

```bash
cd /path/to/SD_Lab
mvn clean package
```

### 4. Configure Email (Optional)

#### Using Gmail
```bash
# Get app password from: https://myaccount.google.com/apppasswords
# Select "Mail" and "Windows Computer", copy password

export SMTP_HOST=smtp.gmail.com
export SMTP_PORT=587
export SMTP_USER=your-email@gmail.com
export SMTP_PASSWORD=xxxx xxxx xxxx xxxx
export NOTIFICATION_EMAIL_FROM=your-email@gmail.com
```

#### Using Custom SMTP Server
```bash
export SMTP_HOST=mail.company.com
export SMTP_PORT=587
export SMTP_USER=your-username
export SMTP_PASSWORD=your-password
export NOTIFICATION_EMAIL_FROM=notifications@company.com
```

### 5. Configure RabbitMQ Connection (Optional)

```bash
# If using non-default RabbitMQ setup
export RABBITMQ_HOST=rabbitmq.example.com
export RABBITMQ_PORT=5672
export RABBITMQ_USER=guest
export RABBITMQ_PASSWORD=guest
export RABBITMQ_VHOST=/
```

### 6. Run Application

```bash
java -jar target/SD_Lab-1.0-SNAPSHOT.jar
```

**Expected Output:**
```
[INFO] Database initialized successfully
[INFO] RabbitMQ infrastructure initialized successfully
[INFO] Event Publisher initialized
[INFO] Email Notification Listener started
[INFO] All event listeners registered with RabbitMQ

[Login Screen Opens]
```

### 7. Login

**Default Credentials:**
- Username: `admin`
- Password: `admin123`
- Role: `ADMINISTRATOR`

---

## Testing Event-Driven Features

### Test 1: Book Event Publishing
```bash
# 1. Login as admin/admin123
# 2. Go to Books tab
# 3. Click "Add Book"
# 4. Fill in: Title="Test Book", Author="Test Author", ISBN="123"
# 5. Click Save

# Console output:
# [EVENT] Published: CREATED - Book
# [INFO] Email sent to: admin@library.local | Subject: New Book Added to Catalog
```

### Test 2: Loan Event Publishing
```bash
# 1. Go to Loans tab
# 2. Click "Issue Loan"
# 3. Select book and member, set due date
# 4. Click Save

# Console output:
# [EVENT] Published: ISSUED - Loan
# [INFO] Email sent to: admin@library.local | Subject: Loan Confirmation
```

### Test 3: Export Books as JSON
```bash
# 1. Go to Books tab
# 2. Click "Export as JSON"
# 3. Select format and location

# File created: /tmp/library_exports/books_export_YYYYMMDD_HHMMSS.json
```

### Test 4: Role-Based Access Control
```bash
# 1. Login as admin
# 2. Go to Users tab
# 3. Create new user: "testuser" / "password" / Role: "LIBRARIAN"
# 4. Logout and login as testuser
# 5. Try to delete a book

# Expected: SecurityException - "Access denied: insufficient permissions"
```

---

## Key Features by Role

### VISITOR (No Login)
- ✓ Browse books
- ✗ Cannot modify data
- ✗ Cannot export

### LIBRARIAN
- ✓ Browse books
- ✓ Add/Edit books
- ✓ Manage members
- ✓ Issue/Return loans
- ✓ Export data (JSON/XML/CSV)
- ✗ Cannot delete books
- ✗ Cannot manage users

### ADMINISTRATOR
- ✓ All Librarian permissions
- ✓ Delete books
- ✓ Delete members
- ✓ Delete loans
- ✓ Manage user accounts

---

## Export Formats

### JSON Export
```bash
# File: books_export_20260528_143022.json
# Format:
[
  {
    "id": 1,
    "title": "The Hobbit",
    "author": "J.R.R. Tolkien",
    ...
  }
]
```

### XML Export
```bash
# File: books_export_20260528_143022.xml
# Format:
<items>
  <Book>
    <id>1</id>
    <title>The Hobbit</title>
    ...
  </Book>
</items>
```

### CSV Export
```bash
# File: books_export_20260528_143022.csv
# Format:
id,title,author,isbn,genre,publishedDate,availableCopies,totalCopies
1,The Hobbit,J.R.R. Tolkien,9780261102217,Fantasy,1937-09-21,2,5
```

---

## Design Patterns Implemented

### Singleton Pattern
- **DatabaseConnection**: Single database connection instance
- **SessionContext**: Single user session state
- **RabbitMQPublisher**: Single event publisher instance

### Observer Pattern
- BookService → Events → RabbitMQ → NotificationListener → Email
- Decoupled services via event-driven communication

### Strategy Pattern
- ExportStrategy interface with JsonExportStrategy, XmlExportStrategy, CsvExportStrategy
- Runtime selection of export format

---

## Architecture Overview

```
┌─────────────────────────────────┐
│      Swing UI (Controllers)     │
├─────────────────────────────────┤
│     Service Layer (Events)      │
├─────────────────────────────────┤
│     Event Publisher (RabbitMQ)  │
├─────────────────────────────────┤
│  Message Broker (RabbitMQ)      │
├─────────────────────────────────┤
│  Notification Listener (SMTP)   │
├─────────────────────────────────┤
│   Database (MySQL) / Export     │
└─────────────────────────────────┘
```

---

## Troubleshooting

### RabbitMQ Connection Error
```bash
# Check if RabbitMQ is running
telnet localhost 5672

# If using Docker, check container
docker ps | grep rabbitmq

# Logs continue without RabbitMQ (graceful degradation)
```

### Email Not Sending
```bash
# Check environment variables
echo $SMTP_USER $SMTP_PASSWORD

# Verify SMTP credentials work
telnet smtp.gmail.com 587

# Check email in console (if PLACEHOLDER detected)
```

### Export File Not Created
```bash
# Verify directory permissions
ls -la /tmp/library_exports

# Check disk space
df -h /tmp

# Look for errors in console output
```

### Permission Denied Error
```bash
# Try exporting as LIBRARIAN or ADMINISTRATOR
# VISITOR role cannot export

# Check current user role in console/UI
```

---

## Configuration Reference

| Setting | Default | Environment Variable |
|---------|---------|---------------------|
| DB Host | localhost:3306 | - (in code) |
| DB User | root | - (in code) |
| DB Password | root | - (in code) |
| RabbitMQ Host | localhost | RABBITMQ_HOST |
| RabbitMQ Port | 5672 | RABBITMQ_PORT |
| RabbitMQ User | guest | RABBITMQ_USER |
| RabbitMQ Password | guest | RABBITMQ_PASSWORD |
| SMTP Host | smtp.gmail.com | SMTP_HOST |
| SMTP Port | 587 | SMTP_PORT |
| SMTP User | PLACEHOLDER | SMTP_USER |
| SMTP Password | PLACEHOLDER | SMTP_PASSWORD |

---

## API Documentation

Swagger UI available at: **http://localhost:7070/swagger-ui**

All endpoints documented with OpenAPI 3.0 annotations.

---

## Performance Notes

- Event publishing: ~1-5ms per event (RabbitMQ)
- Email sending: ~500-2000ms per email (SMTP)
- Export generation: Scales with data size (100 books ~10ms)
- Database queries: Optimized with proper indexes

---

## Support

For issues or questions, refer to:
- **ASSIGNMENT_2_DOCUMENTATION.md** - Detailed technical documentation
- **RabbitMQ Docs**: https://www.rabbitmq.com/documentation.html
- **Jackson Docs**: https://github.com/FasterXML/jackson-databind/wiki
- **Java Mail Docs**: https://jakarta.ee/specifications/mail/

