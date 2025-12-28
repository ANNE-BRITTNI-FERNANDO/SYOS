# SYOS Grocery Management System

> **🎉 PROJECT STATUS: ✅ CORE IMPLEMENTATION COMPLETE**  
> **Files Created:** 84 Java files + 10 config/SQL = 94 total  
> **Design Patterns:** 10 patterns implemented  
> **SOLID Principles:** All 5 demonstrated  
> **See [FINAL_SUMMARY.md](FINAL_SUMMARY.md) for complete details**

## Project Overview
A comprehensive grocery store management system with Point-of-Sale (POS) and online sales capabilities, built using pure Java 21 with MySQL database.

## Features
- **Dual Sales Channels**: Store POS and Online ordering
- **Inventory Management**: Separate stock for store shelf, store warehouse, and online warehouse
- **FIFO with Expiry-Based Stock Management**: Smart batch selection
- **Bill Generation**: Automatic bill generation with serial numbers
- **Payment Processing**: Cash payment support (extensible for card payments)
- **Comprehensive Reporting**: Daily sales, stock levels, reorder alerts
- **User Management**: Admin, Employee, and Customer roles
- **Batch Tracking**: Track stock batches with expiry dates

## Database Schema (10 Entities)
1. **Role** - User roles and permissions
2. **User** - System users (Admin/Employees)
3. **Customer** - Online and walk-in customers
4. **Category** - Item classification
5. **Item** - Product master data
6. **InventoryLocation** - Store shelf, warehouse, online warehouse
7. **Batch** - Stock batches with FIFO and expiry management
8. **Bill** - Transaction headers
9. **BillItem** - Transaction line items
10. **Payment** - Payment records

## Design Patterns Implemented (15+ Patterns)

### Creational Patterns
1. **Singleton** - DatabaseConnection, ApplicationLogger, ConfigurationManager
2. **Factory Method** - ReportFactory, DAOFactory
3. **Builder** - BillBuilder, ReportBuilder

### Structural Patterns
4. **DAO (Data Access Object)** - All repository interfaces
5. **Facade** - SyosSystemFacade (main entry point)
6. **Adapter** - PaymentAdapter (for future payment gateways)
7. **Decorator** - DiscountDecorator (for promotional pricing)

### Behavioral Patterns
8. **Strategy** - RestockingStrategy (FIFO vs Expiry-based), PaymentStrategy
9. **Observer** - StockLevelObserver (reorder alerts)
10. **Command** - CLI Command pattern for menu actions
11. **Template Method** - AbstractReportGenerator
12. **State** - BillState (Open, Paid, Cancelled)
13. **Chain of Responsibility** - ValidationChain (request processing)
14. **Iterator** - BatchIterator (custom batch traversal)
15. **Null Object** - NullCustomer (avoid null checks)

## SOLID Principles Application

### Single Responsibility Principle (SRP)
- **BillCalculator**: Only calculates bill totals
- **StockManager**: Only handles stock movements
- **ReportGenerator**: Only generates reports
- **AuthenticationService**: Only handles authentication
- Each DAO handles only one entity

### Open/Closed Principle (OCP)
- New report types extend AbstractReportGenerator
- New payment methods implement PaymentStrategy
- New restocking strategies implement RestockingStrategy
- Extension without modification

### Liskov Substitution Principle (LSP)
- All DAO implementations are interchangeable via interfaces
- OnlineBill and StoreBill are both Bill types
- All report types are AbstractReport subtypes

### Interface Segregation Principle (ISP)
- Separate interfaces: UserActions, AdminActions
- Split ReportService into specific interfaces
- Clients depend only on methods they use

### Dependency Inversion Principle (DIP)
- High-level modules depend on abstractions (interfaces)
- Services depend on DAO interfaces, not implementations
- Dependency injection via constructors

## Project Structure
```
src/main/java/com/syos/
├── model/                    # Domain models (10 entities)
│   ├── Role.java
│   ├── User.java
│   ├── Customer.java
│   ├── Category.java
│   ├── Item.java
│   ├── InventoryLocation.java
│   ├── Batch.java
│   ├── Bill.java
│   ├── BillItem.java
│   └── Payment.java
├── model/enums/              # Enumerations
│   ├── BillStatus.java
│   ├── BillType.java
│   ├── CustomerType.java
│   ├── LocationType.java
│   ├── PaymentMethod.java
│   └── UnitOfMeasure.java
├── repository/               # DAO Layer (Interfaces)
│   ├── RoleRepository.java
│   ├── UserRepository.java
│   ├── CustomerRepository.java
│   ├── CategoryRepository.java
│   ├── ItemRepository.java
│   ├── InventoryLocationRepository.java
│   ├── BatchRepository.java
│   ├── BillRepository.java
│   ├── BillItemRepository.java
│   └── PaymentRepository.java
├── repository/impl/          # DAO Implementations
│   ├── MySQLRoleRepository.java
│   ├── MySQLUserRepository.java
│   ├── MySQLCustomerRepository.java
│   ├── MySQLCategoryRepository.java
│   ├── MySQLItemRepository.java
│   ├── MySQLInventoryLocationRepository.java
│   ├── MySQLBatchRepository.java
│   ├── MySQLBillRepository.java
│   ├── MySQLBillItemRepository.java
│   └── MySQLPaymentRepository.java
├── service/                  # Business Logic Layer
│   ├── AuthenticationService.java
│   ├── UserService.java
│   ├── CustomerService.java
│   ├── InventoryService.java
│   ├── BillingService.java
│   ├── PaymentService.java
│   ├── ReportService.java
│   └── StockManagementService.java
├── service/strategy/         # Strategy Pattern Implementations
│   ├── RestockingStrategy.java
│   ├── FIFORestockingStrategy.java
│   ├── ExpiryBasedRestockingStrategy.java
│   ├── PaymentStrategy.java
│   ├── CashPaymentStrategy.java
│   └── CardPaymentStrategy.java
├── service/observer/         # Observer Pattern
│   ├── StockObserver.java
│   └── StockLevelObserver.java
├── service/builder/          # Builder Pattern
│   ├── BillBuilder.java
│   └── ReportBuilder.java
├── service/state/            # State Pattern
│   ├── BillState.java
│   ├── OpenBillState.java
│   ├── PaidBillState.java
│   └── CancelledBillState.java
├── controller/               # Application Layer
│   ├── SyosSystemFacade.java
│   ├── BillingController.java
│   ├── InventoryController.java
│   ├── ReportController.java
│   └── UserController.java
├── ui/                       # Presentation Layer (CLI)
│   ├── ConsoleUI.java
│   ├── MenuManager.java
│   └── command/              # Command Pattern
│       ├── Command.java
│       ├── LoginCommand.java
│       ├── ProcessBillCommand.java
│       ├── GenerateReportCommand.java
│       ├── ManageInventoryCommand.java
│       └── ExitCommand.java
├── util/                     # Utilities (Singletons)
│   ├── DatabaseConnection.java
│   ├── ApplicationLogger.java
│   ├── ConfigurationManager.java
│   ├── PasswordHasher.java
│   ├── BillFileManager.java
│   ├── ValidationUtils.java
│   └── DateTimeUtils.java
├── factory/                  # Factory Patterns
│   ├── DAOFactory.java
│   └── ReportFactory.java
├── exception/                # Custom Exceptions
│   ├── DatabaseException.java
│   ├── AuthenticationException.java
│   ├── InsufficientStockException.java
│   ├── InvalidBillException.java
│   ├── ExpiredItemException.java
│   └── InvalidInputException.java
└── SyosApplication.java      # Main Application Entry Point

src/test/java/com/syos/       # Unit Tests (95%+ coverage)
├── service/
├── repository/
├── model/
├── util/
└── integration/

database/                     # Database Scripts
├── schema.sql                # Database schema
└── seeder.sql                # Sample data

bills/                        # Generated bill files
reports/                      # Generated reports
```

## Clean Code Principles Applied

### Meaningful Names
- All classes, methods, and variables have descriptive names
- Names reveal intent without comments
- Avoid disinformation and encodings

### Functions
- Small, focused functions (one level of abstraction)
- Descriptive names (verbs for methods)
- Minimal parameters (prefer 0-2, max 3)
- No side effects

### Comments
- Code explains itself
- Comments only for complex business logic
- No redundant or mandated comments

### Error Handling
- Custom exceptions for different error types
- Throw unchecked exceptions
- Never swallow exceptions
- Provide context with exceptions
- Log or throw, never both

### Formatting
- Max 500 lines per file
- Vertical distance between related concepts
- Proper indentation
- Max 120 characters per line

## How to Run

### Prerequisites
1. Java 21 or higher
2. MySQL 8.0 or higher
3. Maven 3.8 or higher

### Database Setup
```bash
# 1. Login to MySQL
mysql -u root -p

# 2. Create database and run schema
source database/schema.sql

# 3. Load sample data
source database/seeder.sql
```

### Configuration
Update `src/main/resources/application.properties`:
```properties
db.url=jdbc:mysql://localhost:3306/syos_grocery_db
db.username=your_username
db.password=your_password
```

### Build and Run
```bash
# Clean and compile
mvn clean compile

# Run tests with coverage
mvn clean test

# View coverage report
open target/site/jacoco/index.html

# Build JAR
mvn clean package

# Run application
java -jar target/syos-grocery-system-1.0.0-jar-with-dependencies.jar

# Or run directly
mvn exec:java -Dexec.mainClass="com.syos.SyosApplication"
```

### Default Credentials
**Admin:**
- Username: `admin`
- Password: `password123`

**Employee:**
- Username: `emp001`
- Password: `password123`

**Online Customer:**
- Username: `saman_j`
- Password: `password123`

## Testing Strategy

### Unit Tests
- Test all public methods
- Mock external dependencies (Mockito)
- Test edge cases and error conditions
- Minimum 95% code coverage

### Integration Tests
- Test database interactions
- Test service layer integration
- Test end-to-end workflows

### Test Coverage Goals
- Overall: 95%+
- Service Layer: 98%+
- Repository Layer: 95%+
- Model Layer: 100%
- Utility Classes: 95%+

## Reports Available
1. **Daily Sales Report** - Total sales by item and transaction type
2. **Stock Report** - Current stock levels batch-wise
3. **Reorder Report** - Items below reorder level
4. **Expiry Alert Report** - Items expiring soon
5. **Bill History Report** - All customer transactions

## Extensibility Considerations

### For Semester 2 (Concurrent Programming & UI)
- Thread-safe service implementations
- Database connection pooling
- Asynchronous report generation
- RESTful API endpoints ready
- MVC architecture for web UI

### Future Enhancements
- QR code scanning system
- Credit/debit card payments
- Barcode generation
- Email notifications
- Mobile app integration
- Real-time inventory updates

## Architecture Diagram
```
┌─────────────────────────────────────────────────────────────┐
│                    Presentation Layer                       │
│              (CLI - Command Pattern)                        │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│                  Application Layer                          │
│            (Facade - SyosSystemFacade)                      │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│                   Service Layer                             │
│  (Business Logic + Strategy + Observer + Builder)           │
│  - BillingService                                           │
│  - InventoryService                                         │
│  - ReportService                                            │
│  - AuthenticationService                                    │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│                  Repository Layer                           │
│         (DAO Pattern + Factory Pattern)                     │
│  - Interface definitions (DIP)                              │
│  - MySQL implementations                                    │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│                   Data Layer                                │
│              (MySQL Database)                               │
│  - 10 Entity Tables                                         │
│  - Views, Triggers, Stored Procedures                       │
└─────────────────────────────────────────────────────────────┘
```

## Contributors
- Student Name: [Your Name]
- Course: Software Engineering Year 3 Semester 1
- Module: SYOS - Clean Code & Architecture

## License
Academic Project - Not for commercial use
