# Budget Management System

**ISTANBUL RUMELI UNIVERSITY**  
**Faculty of Engineering and Natural Sciences**  
**Department of Computer Engineering**  
**Object-Oriented Programming — BLG202 TERM PROJECT REPORT**

**Author:**
* İlayda Meryem Coşkun 

**Supervisor:** Asst. Prof. Somaiyeh Dehghan

---

## 1. Introduction
This project is a comprehensive Budget Management System developed using **Java 17** and **Spring Boot 3.x** for the Object-Oriented Programming course. The system consolidates personal income/expense tracking, category-based budget limit management, recurring payment reminders, and multi-currency conversion into a single, unified application.

The core objective of the project is to implement structural, creational, and behavioral design patterns to solve real-world software engineering challenges. The system seamlessly integrates a total of **7 design patterns** to achieve loose coupling, extensibility, and maintainability.

### Tech Stack
* **Language:** Java 17
* **Framework:** Spring Boot 3.x (Spring Data JPA, Spring Context)
* **GUI:** Java Swing (JFrame-based desktop architecture)
* **Database:** H2 (Embedded, managed via JPA/Hibernate)
* **Build Tool:** Maven

---

## 2. Implemented Design Patterns

### 2.1 Factory Method
* **Purpose:** Delegates object instantiation to factory classes, decoupling the core application logic from concrete transaction classes.
* **Implementation:** `TransactionFactory` acts as the abstract creator. `IncomeFactory` and `ExpenseFactory` override the creation method to return corresponding `INCOME` or `EXPENSE` objects. `BudgetServiceImpl` handles additions through these factories without knowing concrete implementations.

### 2.2 Abstract Factory
* **Purpose:** Provides an interface for creating families of related or dependent objects without specifying their concrete classes.
* **Implementation:** `NotificationAbstractFactory` outlines the structural dialog and status components. `WarningNotificationFactory` and `SuccessNotificationFactory` generate specialized UI feedback alerts.

### 2.3 Singleton
* **Purpose:** Ensures that a class has only one instance while providing a global access point to it.
* **Implementation:** `BudgetManager` utilizes **double-checked locking** with `volatile` and `synchronized` blocks to guarantee thread-safe operations across the service layer and Swing UI components.

### 2.4 Observer
* **Purpose:** Defines a one-to-many dependency between objects so that when one object changes state, all its dependents are notified automatically.
* **Implementation:** `BudgetManager` serves as the Subject. When category expenses exceed threshold limits, it automatically broadcasts notifications to `AlertObserver` (triggers a UI pop-up) and `LogObserver` (logs timestamped telemetry to the console).

### 2.5 Decorator
* **Purpose:** Dynamically attaches additional responsibilities to an object without altering its baseline structure.
* **Implementation:** `TransactionDecorator` wraps baseline transactions. `UrgentTransactionDecorator` prefixes titles with `[URGENT]`, while `RecurringTransactionDecorator` appends `[RECURRING]` tags along with customized statement intervals.

### 2.6 Adapter
* **Purpose:** Allows incompatible interfaces to collaborate by converting the interface of a class into another interface expected by the client.
* **Implementation:** `CurrencyConverter` provides the standard interface. `TlConverter`, `UsdConverter` (fixed rate: 38.50), and `EurConverter` (fixed rate: 41.80) adjust raw input currency into standard exchange rates flawlessly.

### 2.7 Strategy
* **Purpose:** Defines a family of algorithms, encapsulates each one, and makes them interchangeable at runtime.
* **Implementation:** `ReportStrategy` governs data output. Users can dynamically switch between `MonthlyReportStrategy`, `CategoryReportStrategy`, and `IncomeExpenseReportStrategy` to compile distinct analytical summaries within `ReportContext`.
