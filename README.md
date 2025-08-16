# Library Management System API

A comprehensive REST API for managing library operations including book management, member services, borrowing transactions, and user activities.

## 🚀 Features Overview

### 🔐 Authentication & Authorization
- **JWT-based authentication** with secure token management
- **Role-based access control** (ADMIN, LIBRARIAN, STAFF)
- **User registration and login** with password encryption
- **Session management** with logout functionality
- **Activity logging** for all user actions

### 📚 Book Management
- **Complete book lifecycle management** (Create, Read, Update, Delete)
- **Advanced search capabilities** by title, author, category, publisher, ISBN
- **Multi-copy book support** with availability tracking
- **Book status management** (Available, Borrowed, Reserved, Maintenance, Lost, Damaged)
- **ISBN validation** and duplicate prevention
- **Comprehensive book metadata** (publication details, dimensions, reading level, etc.)

### 👥 Member Management
- **Member registration and profile management**
- **Membership status tracking** (Active, Suspended, Expired)
- **Book borrowing limits** with automatic enforcement
- **Member search and filtering** capabilities
- **Membership expiration tracking**

### 📖 Borrowing Operations
- **Intelligent borrowing system** with comprehensive validation
- **Automatic due date calculation** (default 14 days)
- **Fine calculation and management** ($0.50 per day overdue)
- **Book availability tracking** with real-time updates
- **Return processing** with fine assessment
- **Overdue book management** with daily fine accumulation

### 💰 Fine Management
- **Automatic fine calculation** for overdue books
- **Daily fine accumulation** for ongoing overdue items
- **Fine payment processing** with validation
- **Unpaid fine blocking** (prevents borrowing until fines are paid)
- **Fine history tracking** per member

### 📊 Reporting & Analytics
- **Transaction history** with detailed filtering
- **Overdue book reports**
- **Member activity tracking**
- **Book availability reports**
- **Fine collection reports**

## 🏗️ Architecture

### Technology Stack
- **Backend**: Spring Boot 3.x with Java 17
- **Database**: MySQL/PostgreSQL with JPA/Hibernate
- **Security**: Spring Security with JWT
- **Documentation**: Postman Collection
- **Build Tool**: Maven

### Project Structure
```
src/main/java/com/example/librarysystem/
├── controller/          # REST API endpoints
├── service/            # Business logic layer
├── repository/         # Data access layer
├── entity/            # JPA entities
├── dto/               # Data transfer objects
├── config/            # Configuration classes
└── security/          # Security configuration
```

## 🔧 Business Logic Features

### Smart Book Availability Management
The system intelligently manages book availability with the following features:

- **Multi-copy support**: Books can have multiple copies with individual tracking
- **Real-time availability updates**: Available copies are updated automatically during borrowing/returning
- **Status synchronization**: Book status is automatically updated based on availability
- **Validation safeguards**: Prevents negative available copies and ensures data integrity

```java
// Example: Book availability validation
if (newAvailableCopies < 0) {
    throw new RuntimeException("Cannot reduce available copies below 0");
}
if (newAvailableCopies > b.getTotalCopies()) {
    throw new RuntimeException("Available copies cannot exceed total copies");
}
```

### Comprehensive Borrowing Validation
The borrowing process includes multiple layers of validation:

1. **Member validation**:
   - Active membership status
   - Book borrowing limits
   - Unpaid fines check

2. **Book validation**:
   - Book existence and availability
   - Available copies check
   - Duplicate borrowing prevention

3. **User validation**:
   - Staff member authentication
   - Proper authorization

```java
// Example: Unpaid fines check
double totalUnpaidFines = getTotalUnpaidFinesForMember(requestDto.getMemberId());
if (totalUnpaidFines > 0) {
    throw new RuntimeException("Member has unpaid fines of $" + 
        String.format("%.2f", totalUnpaidFines) + ". Please pay fines before borrowing.");
}
```

### Advanced Fine Management
The fine system provides comprehensive overdue book management:

- **Daily fine accumulation**: Fines are calculated and updated daily for overdue books
- **Automatic fine calculation**: Fines are computed at $0.50 per day overdue
- **Fine payment validation**: Prevents double payments and validates fine amounts
- **Borrowing restrictions**: Members with unpaid fines cannot borrow new books

```java
// Example: Daily fine calculation
public void calculateDailyFines() {
    List<BorrowingTransaction> overdueTransactions = getOverdueTransactions();
    for (BorrowingTransaction transaction : overdueTransactions) {
        if (transaction.getStatus() == TransactionStatus.BORROWED) {
            long daysOverdue = LocalDate.now().toEpochDay() - 
                              transaction.getDueDate().toEpochDay();
            double fineAmount = daysOverdue * 0.50; // $0.50 per day
            transaction.setFineAmount(fineAmount);
            borrowingTransactionRepository.save(transaction);
        }
    }
}
```

### Member Book Limit Enforcement
The system enforces member borrowing limits with intelligent validation:

- **Dynamic limit checking**: Validates against member's maximum allowed books
- **Real-time count updates**: Updates current books borrowed count automatically
- **Validation safeguards**: Prevents negative counts and exceeding limits

```java
// Example: Member book limit validation
if (newCurrentBooks < 0) {
    throw new RuntimeException("Cannot reduce current books borrowed below 0");
}
if (newCurrentBooks > m.getMaxBooksAllowed()) {
    throw new RuntimeException("Current books borrowed cannot exceed maximum books allowed");
}
```

## 📋 API Endpoints

### Public Endpoints (No Authentication Required)
- `GET /` - Health check
- `POST /api/auth/register` - User registration
- `POST /api/auth/login` - User authentication
- `GET /api/books` - Get all books
- `GET /api/books/{id}` - Get book by ID
- `GET /api/books/isbn/{isbn}` - Get book by ISBN
- `GET /api/books/available` - Get available books
- `GET /api/books/search/title?title={title}` - Search books by title
- `GET /api/books/search/author?authorName={name}` - Search books by author
- `GET /api/members` - Get all members
- `GET /api/members/{id}` - Get member by ID
- `GET /api/members/active` - Get active members
- `GET /api/borrowing` - Get all transactions
- `GET /api/borrowing/overdue` - Get overdue transactions

### Protected Endpoints (Require JWT Token)

#### User Management (ADMIN Only)
- `GET /api/users` - Get all users
- `GET /api/users/{id}` - Get user by ID
- `POST /api/users` - Create user
- `PUT /api/users/{id}` - Update user
- `DELETE /api/users/{id}` - Delete user

#### Book Management (ADMIN/LIBRARIAN)
- `POST /api/books` - Create book
- `PUT /api/books/{id}` - Update book
- `DELETE /api/books/{id}` - Delete book

#### Member Management (ADMIN/LIBRARIAN)
- `POST /api/members` - Create member
- `PUT /api/members/{id}` - Update member
- `DELETE /api/members/{id}` - Delete member

#### Borrowing Operations (ADMIN/LIBRARIAN/STAFF)
- `POST /api/borrowing/borrow` - Borrow a book
- `POST /api/borrowing/return/{transactionId}?returnedToUserId={userId}` - Return a book
- `POST /api/borrowing/pay-fine/{transactionId}` - Pay fine

#### User Activities (ADMIN Only)
- `GET /api/activities` - Get all activities
- `GET /api/activities/user/{userId}` - Get activities by user
- `GET /api/activities/type/{type}` - Get activities by type
- `GET /api/activities/date-range?startDate={date}&endDate={date}` - Get activities by date range

## 🗄️ Database Schema

### Core Entities
- **Users**: System users with roles and authentication
- **Members**: Library members with borrowing privileges
- **Books**: Library books with metadata and availability
- **Authors**: Book authors with relationships
- **Categories**: Book categories for classification
- **Publishers**: Book publishers
- **BorrowingTransactions**: Borrowing and return records
- **UserActivities**: User action logging

### Key Relationships
- Books can have multiple authors and categories
- Members can borrow multiple books
- Users can process multiple transactions
- All activities are logged with user tracking

## 🔒 Security Features

### Authentication
- JWT token-based authentication
- Password encryption using BCrypt
- Token expiration and refresh mechanisms
- Secure logout with token invalidation

### Authorization
- Role-based access control (RBAC)
- Endpoint-level security
- Method-level security annotations
- User activity logging for audit trails

### Data Protection
- Input validation and sanitization
- SQL injection prevention
- XSS protection
- CSRF protection

## 🚀 Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+ or PostgreSQL 12+
- IDE (IntelliJ IDEA, Eclipse, VS Code)

### Installation

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd librarysystem
   ```

2. **Configure database**
   - Update `application.properties` with your database credentials
   - Run the database initialization script: `database/init.sql`

3. **Build the project**
   ```bash
   mvn clean install
   ```

4. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

5. **Access the API**
   - Base URL: `http://localhost:8080`
   - Import the Postman collection: `postman/Library_Management_System_API.postman_collection.json`

### Configuration

#### Database Configuration
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/library_system
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=validate
```

#### JWT Configuration
```properties
jwt.secret=your_jwt_secret_key
jwt.expiration=86400000
```

## 📊 Business Rules

### Borrowing Rules
1. Members must have active membership status
2. Members cannot exceed their book borrowing limit
3. Members with unpaid fines cannot borrow books
4. Books must have available copies
5. Members cannot borrow the same book twice
6. Default borrowing period is 14 days

### Fine Rules
1. Fine rate: $0.50 per day overdue
2. Fines accumulate daily for overdue books
3. Fines are calculated when books are returned
4. Members must pay fines before borrowing new books
5. Fine payments are tracked and validated

### Book Management Rules
1. ISBN must be unique across all books
2. Available copies cannot exceed total copies
3. Available copies cannot go below 0
4. Book status is automatically updated based on availability
5. Books with 0 available copies are marked as "BORROWED"

### Member Management Rules
1. Member ID must be unique
2. Email addresses must be unique
3. Current books borrowed cannot exceed maximum allowed
4. Current books borrowed cannot go below 0
5. Membership status affects borrowing privileges

## 🔄 Scheduled Tasks

### Daily Fine Calculation
The system includes a scheduled task for daily fine calculation:

```java
@Scheduled(cron = "0 0 1 * * ?") // Run daily at 1 AM
public void calculateDailyFines() {
    borrowingService.calculateDailyFines();
}
```

This ensures that fines are properly accumulated for overdue books.

## 📈 Monitoring and Logging

### Activity Logging
- All user actions are logged with timestamps
- Activity types include: LOGIN, LOGOUT, CREATE, UPDATE, DELETE, BORROW, RETURN
- Activities are associated with specific users
- Audit trail for compliance and debugging

### Error Handling
- Comprehensive exception handling
- Detailed error messages for debugging
- Proper HTTP status codes
- Validation error responses

## 🧪 Testing

### API Testing
- Complete Postman collection with all endpoints
- Pre-configured test data
- Environment variables for different configurations
- Example requests and responses

### Business Logic Testing
- Service layer unit tests
- Repository layer integration tests
- End-to-end API tests
- Validation and error scenario tests

## 🔧 Maintenance

### Database Maintenance
- Regular backup procedures
- Index optimization
- Query performance monitoring
- Data archival strategies

### Application Maintenance
- Log rotation and management
- Performance monitoring
- Security updates
- Feature enhancements

## 📝 API Documentation

### Request/Response Examples

#### Borrow a Book
```json
POST /api/borrowing/borrow
{
  "memberId": 1,
  "bookId": 1,
  "borrowedByUserId": 1,
  "dueDate": "2024-02-15",
  "notes": "Borrowing for research"
}
```

#### Create a Book
```json
POST /api/books
{
  "title": "The Lord of the Rings",
  "isbn": "978-0-618-00222-1",
  "publicationYear": 1954,
  "totalCopies": 5,
  "availableCopies": 5,
  "publisherId": 1
}
```

#### Return a Book
```
POST /api/borrowing/return/1?returnedToUserId=1
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Submit a pull request


**Library Management System API** - A robust, scalable solution for modern library operations with comprehensive business logic and security features.
