# Library Management System — Assignment 1 Documentation

---

## 1. Problem Definition

The goal of this project is to implement a **Library Management System** — a desktop application that manages a set of domain entities related to a public library. The application allows different types of users to interact with the system according to their assigned role and permissions.

The system manages four core entities: **Books**, **Members**, **Loans**, and **Users**. It supports browsing the book catalog, issuing and returning book loans, registering library members, and administering user accounts.

The application is built using a layered **MVC (Model–View–Controller)** architecture, with a Java Swing graphical interface and a MySQL relational database for persistent storage.

This document is structured as follows:

- **Section 2 — Analysis Phase**: defines the functional requirements and use cases of the system.
- **Section 3 — Design Phase**: describes the architecture, database schema, component structure, design patterns, class diagrams, and sequence diagrams.
- **Section 4 — Implementation Phase**: presents the technology stack, project structure, and user manual.
- **Section 5 — Testing and Validation**: describes how the system was verified against the requirements.

**Deliverables for Assignment 1:**
- Full MVC Java application source code (Maven project)
- MySQL schema with auto-initialization and seed data on first run
- This documentation

---

## 2. Analysis Phase — Use Cases & Requirements

### 2.1 Functional Requirements

**Authentication & Authorization**
- FR-01: The system must allow users to log in using a username and password.
- FR-02: The system must allow unauthenticated users to browse the book catalog as a Visitor.
- FR-03: The system must enforce role-based access control — each action is permitted only to users with the required role.
- FR-04: User passwords must be stored as BCrypt hashes, never in plain text.

**Book Management**
- FR-05: The system must display a list of all books in the catalog.
- FR-06: The system must allow searching books by title or author keyword.
- FR-07: The system must allow sorting books by title, author, published date, or genre, in ascending or descending order.
- FR-08: Librarians and Administrators must be able to add new books.
- FR-09: Librarians and Administrators must be able to edit existing books.
- FR-10: Administrators must be able to delete books.

**Member Management**
- FR-11: Librarians and Administrators must be able to list and search library members.
- FR-12: Librarians and Administrators must be able to add and edit members.
- FR-13: Administrators must be able to delete members.

**Loan Management**
- FR-14: Librarians and Administrators must be able to issue a book loan to a member.
- FR-15: The system must prevent issuing a loan if no copies of the book are available.
- FR-16: Librarians and Administrators must be able to mark a loan as returned.
- FR-17: The system must automatically update the available copies count when a loan is issued or returned.
- FR-18: The system must allow filtering loans by status: All, Active, or Overdue.
- FR-19: Administrators must be able to delete loan records.

**User Management**
- FR-20: Administrators must be able to create, edit, and delete system user accounts.
- FR-21: Administrators must be able to assign roles (Visitor, Librarian, Administrator) to users.
- FR-22: Administrators must be able to change any user's password.

**Initialization**
- FR-23: On first run, the system must automatically create the database schema.
- FR-24: On first run, the system must seed a default Administrator account, 8 classic books, and 10 library members.

---

### 2.2 Use Cases

#### Actors
| Actor | Description |
|---|---|
| **Visitor** | Unauthenticated user. Can only browse the book catalog. |
| **Librarian** | Authenticated domain role. Manages books, members, and loans. |
| **Administrator** | Authenticated superuser. Full access including user management and deletion. |

---

#### UC-01: Browse Book Catalog
- **Actor:** Visitor, Librarian, Administrator
- **Description:** The user opens the Books tab. The system displays all books. The user may type a keyword to search by title or author, select a sort column, and toggle ascending/descending order.
- **Result:** A filtered and sorted list of books is displayed.

#### UC-02: Login
- **Actor:** Librarian, Administrator
- **Description:** The user enters a username and password on the login screen and clicks Login. The system verifies the credentials against the stored BCrypt hash.
- **Result:** On success, the user is taken to the main window with tabs matching their role. On failure, an error message is shown.

#### UC-03: Add Book
- **Actor:** Librarian, Administrator
- **Description:** The authenticated user clicks "Add Book", fills in the form (title, author, ISBN, genre, published date, total copies), and saves.
- **Result:** The new book is persisted to the database and appears in the list.

#### UC-04: Edit Book
- **Actor:** Librarian, Administrator
- **Description:** The user selects a book row, clicks "Edit Book", modifies fields, and saves.
- **Result:** The book record is updated in the database.

#### UC-05: Delete Book
- **Actor:** Administrator
- **Description:** The Administrator selects a book row and clicks "Delete Book". A confirmation dialog is shown.
- **Result:** The book is removed from the database.

#### UC-06: Manage Members
- **Actor:** Librarian, Administrator
- **Description:** The user navigates to the Members tab. They can search by name, add new members, and edit existing ones. Administrators can also delete members.
- **Result:** Member records are created, updated, or removed in the database.

#### UC-07: Issue Loan
- **Actor:** Librarian, Administrator
- **Description:** The user clicks "Issue Loan", enters a Book ID, Member ID, and due date. The system checks that at least one copy is available.
- **Result:** A loan record is created, and the book's available copies are decremented by 1.

#### UC-08: Return Book
- **Actor:** Librarian, Administrator
- **Description:** The user selects an active loan row and clicks "Return Book". A confirmation dialog is shown.
- **Result:** The loan status is set to RETURNED, the return date is recorded, and the book's available copies are incremented by 1.

#### UC-09: Manage Users
- **Actor:** Administrator
- **Description:** The Administrator navigates to the Users tab. They can add new users (with any role), edit existing users, change passwords, and delete accounts.
- **Result:** User accounts are created, updated, or removed in the database.

#### UC-10: Logout
- **Actor:** Librarian, Administrator
- **Description:** The user clicks Account → Logout from the menu bar.
- **Result:** The session is cleared and the login screen is shown again.

---

#### Use Case Diagram

```
                        +---------------------------+
                        |   Library Management      |
                        |         System            |
                        |                           |
  [Visitor] ----------->| UC-01 Browse Books        |
                        |                           |
  [Librarian] --------->| UC-02 Login               |
                        | UC-01 Browse Books        |
                        | UC-03 Add Book            |
                        | UC-04 Edit Book           |
                        | UC-06 Manage Members      |
                        | UC-07 Issue Loan          |
                        | UC-08 Return Book         |
                        | UC-10 Logout              |
                        |                           |
  [Administrator] ----->| UC-02 Login               |
    (extends            | UC-01 Browse Books        |
     Librarian)         | UC-03 Add Book            |
                        | UC-04 Edit Book           |
                        | UC-05 Delete Book         |
                        | UC-06 Manage Members      |
                        | UC-07 Issue Loan          |
                        | UC-08 Return Book         |
                        | UC-09 Manage Users        |
                        | UC-10 Logout              |
                        +---------------------------+
```

---

## 3. Design Phase

### 3.1 Architecture Overview

The application follows a **three-tier layered MVC architecture**:

```
┌─────────────────────────────────────┐
│              View Layer             │  Java Swing (JFrame, JPanel, JDialog)
│  LoginView, MainView, BookListView  │
│  MemberListView, LoanListView, ...  │
└────────────────┬────────────────────┘
                 │ user events
┌────────────────▼────────────────────┐
│           Controller Layer          │  Plain Java classes
│  LoginController, BookController    │
│  MemberController, LoanController   │
│  UserController                     │
└────────────────┬────────────────────┘
                 │ delegates to
┌────────────────▼────────────────────┐
│            Model Layer              │
│  ┌──────────────────────────────┐   │
│  │         Service Layer        │   │  Business logic
│  │  BookService, UserService    │   │
│  │  MemberService, LoanService  │   │
│  └──────────────┬───────────────┘   │
│                 │ delegates to      │
│  ┌──────────────▼───────────────┐   │
│  │       Repository Layer       │   │  Data access (JDBC)
│  │  BookRepository, UserRepo... │   │
│  └──────────────┬───────────────┘   │
│                 │ SQL               │
│  ┌──────────────▼───────────────┐   │
│  │         MySQL Database       │   │
│  │  library_db                  │   │
│  └──────────────────────────────┘   │
└─────────────────────────────────────┘
```

**Advantages of this architecture:**
- Clear separation of concerns — UI, logic, and persistence are fully decoupled.
- Repositories can be swapped (e.g., replace MySQL with PostgreSQL) without touching the service or view layers.
- Controllers contain no SQL or business logic, making them easy to test and maintain.

**Disadvantages:**
- More boilerplate than a framework-based approach (e.g., Spring + Hibernate).
- Manual dependency wiring in `Main.java`.

---

### 3.2 Entity-Relationship Diagram

```
┌──────────────┐         ┌──────────────┐
│    users     │         │    books     │
│────────────  │         │──────────── │
│ id (PK)      │         │ id (PK)      │
│ username     │         │ title        │
│ password_hash│         │ author       │
│ role (ENUM)  │         │ isbn         │
└──────────────┘         │ genre        │
                         │ published_   │
                         │   date       │
                         │ available_   │
                         │   copies     │
                         │ total_copies │
                         └──────┬───────┘
                                │ 1
                                │
                         ┌──────▼───────┐
                         │    loans     │
                         │──────────── │
                         │ id (PK)      │
                         │ book_id (FK) │──────> books(id)
                         │ member_id(FK)│──────> members(id)
                         │ loan_date    │
                         │ due_date     │
                         │ return_date  │
                         │ status(ENUM) │
                         └──────────────┘
                                │
                         ┌──────▼───────┐
                         │   members    │
                         │──────────── │
                         │ id (PK)      │
                         │ full_name    │
                         │ email        │
                         │ phone        │
                         │ registration_│
                         │   date       │
                         └──────────────┘
```

**Table descriptions:**

| Table | Purpose | Key Relationships |
|---|---|---|
| `users` | System accounts with roles | Standalone |
| `books` | Library catalog entries | Referenced by `loans` |
| `members` | Library card holders | Referenced by `loans` |
| `loans` | Records of book loans | FK to `books` and `members` |

---

### 3.3 Component: Model Layer

The Model layer contains three sub-layers:

**Entities** (`model/entity/`) — Domain objects representing database rows: `Book`, `User`, `Member`, `Loan`. All boilerplate (getters, setters, constructors, `toString`, `equals`, `hashCode`) is generated at compile time by **Lombok** (`@Data`, `@NoArgsConstructor`, `@AllArgsConstructor`, `@Builder`). Each field is annotated with Swagger `@Schema` for API documentation.

**Repositories** (`model/repository/`) — Interfaces defining data access contracts (`BookRepository`, `UserRepository`, `MemberRepository`, `LoanRepository`). Implementations in `model/repository/impl/` use plain JDBC with `PreparedStatement` for all queries, preventing SQL injection.

**Services** (`model/service/`) — Interfaces and implementations containing business logic. For example:
- `BookServiceImpl` validates that title and author are non-empty before saving.
- `LoanServiceImpl` checks available copies before issuing a loan, and updates the book's copy count on issue/return.
- `UserServiceImpl` uses `PasswordUtil` (BCrypt) to hash passwords on registration and verify them on login.

**Utilities** (`model/util/`):
- `DatabaseConnection` — Singleton JDBC connection factory. Credentials are hardcoded (`root`/`root`, `localhost:3306`).
- `PasswordUtil` — Static BCrypt hash and verify helpers (work factor 12).
- `SessionContext` — Singleton that holds the currently logged-in `User` for the duration of the session.
- `SchemaInitializer` — Runs on startup; creates all 4 tables and seeds the default admin account, 8 books, and 10 members if not already present.
- `SwaggerUiServer` — Starts an embedded Jetty HTTP server (daemon thread) on port **7070**. Serves the interactive Swagger UI at `http://localhost:7070` and the raw spec at `http://localhost:7070/openapi.yaml`.

---

### 3.4 Component: View & Controller Layers

**Controllers** (`controller/`) coordinate between the View and the Service layer. Each controller:
- Receives user input from the view (IDs, form data, button clicks).
- Calls the appropriate service method.
- Enforces role-based access by checking `SessionContext.getCurrentUser().getRole()` before delegating, throwing `SecurityException` if the role is insufficient.
- Never accesses the database directly.

**Views** (`view/`) are Java Swing components:
- `LoginView` — `JFrame` with username/password fields and a "Browse as Visitor" button.
- `MainView` — Singleton `JFrame` with a `JTabbedPane`. Tabs are built dynamically based on the logged-in user's role.
- `BookListView` — `JPanel` with a `JTable`, search `JTextField`, sort `JComboBox`, and role-gated action buttons.
- `BookFormView` — Modal `JDialog` for adding/editing a book.
- `MemberListView` / `MemberFormView` — Same pattern for members.
- `LoanListView` / `LoanFormView` — Same pattern for loans with a filter combo box.
- `UserListView` / `UserFormView` — Admin-only user management views.

---

### 3.5 Design Patterns

| Pattern | Category | Problem Solved | Classes Involved |
|---|---|---|---|
| **MVC** | Architectural | Separates UI, logic, and data | All View, Controller, Service, Repository classes |
| **Singleton** | Creational | Single shared instance | `DatabaseConnection`, `SessionContext`, `MainView` |
| **Repository** | Structural | Abstracts persistence from business logic | `BookRepository` + `BookRepositoryImpl`, etc. |
| **Template Method** (implicit) | Behavioral | Common JDBC pattern (prepare → bind → execute → map) | All `*RepositoryImpl` classes |
| **Factory Method** (implicit) | Creational | `getInstance()` controls object creation | `DatabaseConnection.getInstance()`, `MainView.getInstance()` |

---

### 3.6 Class Diagrams

#### Core Model

```
<<entity>>  @Data @Builder          <<entity>>  @Data @Builder
Book                                User
─────────────────                   ─────────────────
- id: int                           - id: int
- title: String                     - username: String
- author: String                    - passwordHash: String
- isbn: String                      - role: Role
- genre: String                     ─────────────────
- publishedDate: LocalDate          (all getters/setters/
- availableCopies: int               toString/equals
- totalCopies: int                   generated by Lombok)
─────────────────
(all getters/setters/               <<enum>>
 toString/equals                    Role
 generated by Lombok)               ─────────────────
                                    VISITOR
<<entity>>  @Data @Builder          LIBRARIAN
Member                              ADMINISTRATOR
─────────────────
- id: int                           <<entity>>  @Data @Builder
- fullName: String                  Loan
- email: String                     ─────────────────
- phone: String                     - id: int
- registrationDate: LocalDate       - bookId: int
─────────────────                   - memberId: int
(Lombok-generated)                  - loanDate: LocalDate
                                    - dueDate: LocalDate
                                    - returnDate: LocalDate
                                    - status: Status {ACTIVE, RETURNED, OVERDUE}
                                    - bookTitle: String   // JOIN convenience
                                    - memberName: String  // JOIN convenience
                                    ─────────────────
                                    (Lombok-generated)
```

#### Repository Layer

```
<<interface>>                      <<interface>>
BookRepository                     UserRepository
──────────────────────             ──────────────────────
+ save(Book)                       + save(User)
+ update(Book)                     + update(User)
+ delete(int)                      + delete(int)
+ findById(int): Book              + findById(int): Optional<User>
+ findAll(): List<Book>            + findByUsername(String): Optional<User>
+ findByTitle(String): List<Book>  + findAll(): List<User>
+ findByAuthor(String): List<Book>
+ search(String, String, bool)     (similar interfaces for MemberRepository,
        : List<Book>                LoanRepository)
         ▲
         │ implements
BookRepositoryImpl
(JDBC + PreparedStatement)
```

#### Service & Controller Layer

```
<<interface>>           <<class>>               <<class>>
BookService      ◄──── BookServiceImpl   ◄──── BookController
────────────            ─────────────────       ─────────────────
+ addBook()             - bookRepo               - bookService
+ updateBook()          + addBook()  [validates] + getBooks()
+ deleteBook()          + updateBook()           + addBook()  [role check]
+ getBookById()         + deleteBook()           + updateBook()
+ getAllBooks()          + searchBooks()          + deleteBook()
+ searchBooks()                                  - requireRole()
```

---

### 3.7 Sequence Diagrams

#### Login Flow

```
User        LoginView       LoginController     UserService         UserRepository      SessionContext
 │               │                │                  │                    │                  │
 │─ enters ─────►│                │                  │                    │                  │
 │  credentials  │                │                  │                    │                  │
 │               │─ handleLogin() ►│                  │                    │                  │
 │               │                │─ login(u, p) ────►│                    │                  │
 │               │                │                  │─ findByUsername() ─►│                  │
 │               │                │                  │◄── Optional<User> ──│                  │
 │               │                │                  │─ verifyPassword()   │                  │
 │               │                │◄── Optional<User> │                    │                  │
 │               │                │─────────────────────────────────────────────────────────►│
 │               │                │                  setCurrentUser(user)                     │
 │               │                │─ openMainView() ►│                    │                  │
 │               │◄───────────────│                  │                    │                  │
 │               │  MainView.refresh()                │                    │                  │
 │◄──────────────│  (tabs built by role)              │                    │                  │
```

#### Issue Loan Flow

```
Librarian  LoanListView   LoanController    LoanService       BookRepository    LoanRepository
    │            │               │               │                  │                 │
    │─ clicks ──►│               │               │                  │                 │
    │  Issue Loan│               │               │                  │                 │
    │            │─ issueLoan() ─►│               │                  │                 │
    │            │               │─ requireRole()│                  │                 │
    │            │               │─ issueLoan() ─►│                  │                 │
    │            │               │               │─ findById(bookId)►│                 │
    │            │               │               │◄─── Book ─────────│                 │
    │            │               │               │  check copies > 0 │                 │
    │            │               │               │─ save(loan) ──────────────────────►│
    │            │               │               │─ book.availableCopies--             │
    │            │               │               │─ update(book) ────►│                 │
    │            │◄──────────────│               │                  │                 │
    │  loadLoans() (refresh table)               │                  │                 │
```

---

## 4. Implementation Phase — Application

### 4.1 Tools and Technologies

| Technology | Version | Reason for Choice |
|---|---|---|
| **Java** | 20 | Strongly typed, mature ecosystem, excellent Swing GUI support |
| **Java Swing** | (built-in JDK) | No external dependency, sufficient for desktop CRUD UI |
| **MySQL** | 8.x | Widely used relational DBMS, good JDBC support, free |
| **MySQL Connector/J** | 8.3.0 | Official JDBC driver for MySQL |
| **jBCrypt** | 0.4 | Simple, battle-tested BCrypt implementation for password hashing |
| **Lombok** | 1.18.32 | Eliminates boilerplate getters/setters/constructors via annotations (`@Data`, `@Builder`, etc.) |
| **Swagger / OpenAPI 3** | 2.2.21 | Documents the service layer with `@Tag`, `@Operation`, `@Schema` annotations; full spec in `openapi.yaml` |
| **Eclipse Jetty** | 11.0.20 | Embedded HTTP server that serves the interactive Swagger UI at `http://localhost:7070` on app startup |
| **Maven** | 3.x | Standard Java build tool, dependency management |
| **IntelliJ IDEA** | — | IDE used for development |

---

### 4.2 Application Structure

```
src/main/java/org/example/
│
├── Main.java                          ← Entry point. Wires all layers and launches the UI.
│
├── controller/
│   ├── LoginController.java           ← Handles login/logout, sets SessionContext
│   ├── BookController.java            ← CRUD + search for books, enforces role access
│   ├── MemberController.java          ← CRUD + search for members
│   ├── LoanController.java            ← Issue/return/delete loans
│   └── UserController.java            ← Admin-only user management
│
├── model/
│   ├── entity/                        ← Lombok @Data @Builder @NoArgsConstructor @AllArgsConstructor
│   │   ├── Book.java                  ← + Swagger @Schema on every field
│   │   ├── User.java
│   │   ├── Member.java
│   │   └── Loan.java
│   ├── enums/
│   │   └── Role.java                  ← VISITOR, LIBRARIAN, ADMINISTRATOR
│   ├── repository/
│   │   ├── BookRepository.java        ← Interface
│   │   ├── UserRepository.java
│   │   ├── MemberRepository.java
│   │   ├── LoanRepository.java
│   │   └── impl/
│   │       ├── BookRepositoryImpl.java   ← JDBC implementation
│   │       ├── UserRepositoryImpl.java
│   │       ├── MemberRepositoryImpl.java
│   │       └── LoanRepositoryImpl.java
│   ├── service/                       ← Swagger @Tag + @Operation + @Parameter on all methods
│   │   ├── BookService.java
│   │   ├── UserService.java
│   │   ├── MemberService.java
│   │   ├── LoanService.java
│   │   └── impl/
│   │       ├── BookServiceImpl.java   ← Business logic
│   │       ├── UserServiceImpl.java   ← BCrypt login verification
│   │       ├── MemberServiceImpl.java
│   │       └── LoanServiceImpl.java   ← Copy count management
│   └── util/
│       ├── DatabaseConnection.java    ← Singleton JDBC connection factory
│       ├── PasswordUtil.java          ← Static BCrypt hash/verify helpers
│       ├── SessionContext.java        ← Singleton holding the current logged-in User
│       ├── SchemaInitializer.java     ← Creates tables + seeds data on first run
│       └── SwaggerUiServer.java       ← Embedded Jetty server serving Swagger UI at localhost:7070
│
└── view/
    ├── LoginView.java                 ← Login screen
    ├── MainView.java                  ← Main window with role-based tabs
    ├── book/
    │   ├── BookListView.java          ← Table + search + sort
    │   └── BookFormView.java          ← Add/edit dialog
    ├── member/
    │   ├── MemberListView.java
    │   └── MemberFormView.java
    ├── loan/
    │   ├── LoanListView.java          ← Filter by status
    │   └── LoanFormView.java          ← Issue loan dialog
    └── user/
        ├── UserListView.java
        └── UserFormView.java

src/main/resources/
└── openapi.yaml                       ← Full OpenAPI 3.0 specification, served at http://localhost:7070/openapi.yaml
```

---

### 4.3 User Manual

#### Starting the Application
Run `Main.java`. On the first run on a new machine, the system will:
- Automatically create the `library_db` MySQL database and all required tables.
- Seed a default admin account, 8 classic books, and 10 library members.
- Start an embedded Jetty server — the interactive **Swagger UI** is immediately available at **http://localhost:7070**.

If the database cannot be reached, an error dialog is shown and the application exits.

---

#### Login Screen
The login screen presents:
- **Username** and **Password** fields.
- **Login** button — authenticates and opens the main window with role-appropriate tabs.
- **Browse as Visitor** button — opens the main window with read-only access to the book catalog (no login required).

Default credentials:
| Username | Password | Role |
|---|---|---|
| `admin` | `admin123` | Administrator |

---

#### Books Tab (All roles)
- Displays all books in a table with columns: ID, Title, Author, Genre, ISBN, Published Date, Available Copies, Total Copies.
- **Search**: type any keyword and click Search — matches both title and author.
- **Sort**: choose a column from the dropdown; toggle the Ascending checkbox.
- **Add Book** (Librarian/Admin): opens a form dialog. Title and Author are required.
- **Edit Book** (Librarian/Admin): select a row first, then click Edit Book.
- **Delete Book** (Admin only): select a row, click Delete Book, confirm the dialog.

---

#### Members Tab (Librarian + Admin)
- Displays all registered library members.
- **Search by name**: type a name fragment and click Search.
- **Add / Edit Member**: Full Name and Email are required fields.
- **Delete Member** (Admin only): requires confirmation.

---

#### Loans Tab (Librarian + Admin)
- Displays loan records with book title, member name, dates, and status.
- **Filter**: switch between All Loans / Active Loans / Overdue Loans using the dropdown.
- **Issue Loan**: enter the Book ID and Member ID (visible in their respective tabs), and set a due date (defaults to 14 days from today). The system checks that at least one copy is available.
- **Return Book**: select an active loan row and click Return Book. The system records the return date and restores an available copy.
- **Delete Loan** (Admin only): permanently removes the loan record.

---

#### Users Tab (Admin only)
- Displays all system user accounts with their roles.
- **Add User**: set username, password (minimum 6 characters), and role.
- **Edit User**: change username or role. Leave password blank to keep the existing hash.
- **Delete User**: permanently removes the account.

---

#### Logout
Click **Account → Logout** in the menu bar. The session is cleared and the login screen is shown again.

---

## 5. Testing and Validation

### 5.1 Manual Testing

The following scenarios were manually verified:

| Test | Expected Result | Status |
|---|---|---|
| Login with correct credentials | Main window opens with correct tabs | ✅ |
| Login with wrong password | Error message shown, no access granted | ✅ |
| Browse as Visitor | Books tab visible, no add/edit/delete buttons | ✅ |
| Librarian cannot delete books | Delete button not shown in BookListView | ✅ |
| Visitor cannot access Members tab | Tab not present | ✅ |
| Add book with empty title | Validation error shown | ✅ |
| Issue loan with 0 available copies | Error message shown | ✅ |
| Issue loan reduces available copies by 1 | Available count decremented in Books tab | ✅ |
| Return loan increases available copies by 1 | Available count incremented in Books tab | ✅ |
| Password stored as BCrypt hash | Verified via `SELECT password_hash FROM users` in MySQL | ✅ |
| Schema created on fresh database | All 4 tables created, admin + 8 books + 10 members seeded | ✅ |
| Logout and re-login as different user | Correct tabs shown for new role | ✅ |
| Search books by keyword | Filtered results returned | ✅ |
| Sort books ascending/descending | Correct order in table | ✅ |
| Swagger UI accessible at startup | http://localhost:7070 loads interactive API docs | ✅ |

### 5.2 Validation Against Requirements

| Requirement | Validated By |
|---|---|
| FR-01: Login | UC-02 manual test |
| FR-02: Visitor browse | UC-01 manual test as guest |
| FR-03: Role-based access | Button visibility + SecurityException in controllers |
| FR-04: BCrypt passwords | MySQL `SELECT password_hash` shows `$2a$...` hash |
| FR-05 to FR-10: Book CRUD | Manual CRUD operations in Books tab |
| FR-11 to FR-13: Member CRUD | Manual CRUD operations in Members tab |
| FR-14 to FR-19: Loan management | Issue + return flow tested manually |
| FR-20 to FR-22: User management | Admin user creation/edit/delete tested |
| FR-23 to FR-24: Auto-initialization | Verified on clean MySQL instance |
