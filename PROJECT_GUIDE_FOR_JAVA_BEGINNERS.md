# Customer Order & Invoice Management System — beginner's guide

This project is a small **Java console application** for managing customers, products, orders, invoices, and sales reports. It uses **PostgreSQL** to keep data after the program exits. Its Maven artifact is named `HMS`, but the screen and SQL comments describe it more accurately as a *Customer Order & Invoice Management System*.

If you are new to Java, the most useful first idea is this: the program separates jobs into layers. A menu class should not contain SQL; SQL classes should not decide whether a customer has enough credit. This separation is called a **layered architecture**.

## What a user can do

- Register and log in as a customer.
- Browse and filter products.
- Place an order when stock and credit are sufficient.
- View order history, an invoice, and personal order statistics.
- Create products, list customers, and view sales reports from the catalog/analysis menus.

> Important: the menus labelled “Admin” are only labels. There is no admin login or authorization check, so any person who runs the application can use them.

## How to read the project

Start with [`src/main/java/org/example/Main.java`](src/main/java/org/example/Main.java). It creates the application's objects and starts the console. Then follow one feature—placing an order is the best example:

```text
Person types values
        |
ConsoleUI (presentation/UI layer)
        |
OrderService / OrderServiceImpl (business rules)
        |
CustomerRepository + ProductRepository + OrderRepository (database access)
        |
DatabaseConnectionUtil (JDBC connection)
        |
PostgreSQL: customers, products, orders
```

`Main` passes dependencies into constructors instead of having every class create its own dependencies. This is simple **constructor dependency injection**. It makes a class's requirements visible and makes testing/replacement easier.

## Layers and why they exist

| Layer | Packages/files | Responsibility | Why it is separate |
|---|---|---|---|
| Entry point/composition | `Main.java` | Builds the object graph and starts the app. | Keeps setup out of business code. |
| Presentation | `console/ConsoleUI.java` | Reads keyboard input, displays menus/tables, turns invalid input into friendly messages. | A future web UI could reuse the services without reusing console code. |
| Service | `service/` | Validates business rules and coordinates a use case. | Rules such as “credit must cover the order” have one home. |
| Repository (data access) | `repository/` | Runs SQL and maps SQL rows to Java objects. | Database-specific JDBC code does not leak into the UI or services. |
| Domain model | `model/` | Represents core application data: customer, product, order. | Gives the rest of Java meaningful types instead of loose values. |
| DTO/reporting | `dto/` | Carries data shaped for invoices and aggregate reports. | A report is a view of several tables, not a new database entity. |
| Exceptions | `exception/` | Represents expected business failures. | The UI can handle one common exception family. |
| Infrastructure | `util/DatabaseConnectionUtil.java`, resources | Database configuration and JDBC connection creation. | Keeps technical setup centralized. |
| Database | `schema.sql`, `seed.sql` | Defines tables, constraints, and sample rows. | PostgreSQL independently protects basic data integrity. |

### Interfaces and `Impl` classes

For each major service/repository, the project has an interface (for example, `ProductService`) and a concrete implementation (`ProductServiceImpl`). An **interface** describes *what operations are available*; an implementation describes *how they work*. `Main` declares variables using interfaces, which reduces coupling. It would be possible later to replace a JDBC repository with an in-memory or mock implementation without changing the service API.

## Project tree

```text
HMS/
├── pom.xml
├── PROJECT_GUIDE_FOR_JAVA_BEGINNERS.md
└── src/
    └── main/
        ├── java/org/example/
        │   ├── Main.java
        │   ├── console/ConsoleUI.java
        │   ├── dto/                  # invoice and report data
        │   ├── exception/            # business failure types
        │   ├── model/                # Customer, Product, Order
        │   ├── repository/           # JDBC + SQL
        │   ├── service/              # business rules/use cases
        │   └── util/DatabaseConnectionUtil.java
        └── resources/
            ├── db.properties
            ├── schema.sql
            └── seed.sql
```

## Database design

The database has three tables:

```text
customers (1) ───< orders >─── (1) products
```

- One customer can have many orders.
- One product can appear in many orders.
- Each `orders` row represents one product in one order. There is no separate order-header/order-line design, so a multi-product checkout would create multiple order records rather than one grouped order.

| Table | Key columns | Meaning and safeguards |
|---|---|---|
| `customers` | `customer_id`, `email`, `password`, `credit` | ID is generated; email is unique; credit cannot be negative. |
| `products` | `product_no`, `price`, `stock` | Product number is the primary key; price must be positive and stock cannot be negative. |
| `orders` | `order_no`, `order_date`, `customer_id`, `product_no`, `quantity` | ID is generated; foreign keys require an existing customer/product; quantity must be positive. `ON DELETE RESTRICT` prevents deletion of a customer/product that existing orders reference. |

Money uses `BigDecimal` in Java and `NUMERIC(15,2)` in PostgreSQL. This is the correct general choice for currency because binary floating-point (`double`) can represent values such as 0.1 imprecisely.

## The order transaction

`OrderServiceImpl.placeOrder` is the key use case. It validates customer, product, quantity, stock, and credit before modifying data. It then puts these three writes inside one transaction:

```text
begin transaction
  reduce product stock
  reduce customer credit
  insert order
commit only if all three succeed
otherwise rollback all three
```

This is important: without a transaction, stock could be reduced even though saving the order fails. Repository methods `updateStock`, `updateCredit`, and `saveInTransaction` receive the same `Connection`, so they participate in the same transaction.

## File-by-file reference

### Build and resource files

| File | What it contains | Why it is this way |
|---|---|---|
| `pom.xml` | Maven coordinates, Java 8 compiler settings, and PostgreSQL JDBC driver `42.7.2`. | Maven downloads the driver and compiles the standard `src/main` layout. The project uses plain JDBC rather than Spring/JPA, which keeps the database work visible to a learner. |
| `src/main/resources/db.properties` | JDBC URL, database user, and password. | `DatabaseConnectionUtil` loads it from the classpath so connection details are not hard-coded in Java. **Do not commit real credentials in a real project**; use environment variables/secrets and keep a `db.properties.example` instead. |
| `src/main/resources/schema.sql` | `CREATE TABLE` statements, constraints, foreign keys, and a PostgreSQL identity/sequence compatibility block for `customers.customer_id`. | The schema enforces invariants even if a future code path misses a Java validation. `IF NOT EXISTS` makes basic setup repeatable. |
| `src/main/resources/seed.sql` | Five sample customers and five sample products. | Gives new users data to explore. `ON CONFLICT DO NOTHING` avoids duplicate seed rows on reruns. Sample passwords are educational data only, not safe authentication. |

### Startup and presentation

| File | Role | Main details and reason |
|---|---|---|
| `src/main/java/org/example/Main.java` | Application entry point. | Java starts at `main`. The class constructs repository implementations, injects them into services, injects services into `ConsoleUI`, then calls `start()`. This is the application's manual dependency-injection/composition root. |
| `src/main/java/org/example/console/ConsoleUI.java` | Console UI layer. | Owns `Scanner`, menu loops, `switch` choices, display formatting, and parsers for integer, `BigDecimal`, and `LocalDate` input. It calls services—not repositories—then catches `BusinessException` to show human-readable failures. Its customer portal refreshes the customer on each loop so displayed credit reflects a placed order. It also prints invoices, customer statistics, product management, and all analysis reports. `parseLong` exists but is currently unused; it can be removed or used when a future menu needs a long ID. |

### Model layer: core nouns

| File | Represents | Important implementation choices |
|---|---|---|
| `model/Customer.java` | A customer: ID, password, email, available credit. | It has a no-argument constructor and full/partial constructors, getters and setters for easy JDBC/object construction. `equals`/`hashCode` use `customerId`, so two loaded objects with the same stored ID are considered the same customer. `toString` intentionally omits the password. |
| `model/Product.java` | A catalog product: product number, price, stock. | `productNo` is its natural unique identity and is used for `equals`/`hashCode`. `BigDecimal` stores price. |
| `model/Order.java` | One persisted order row: order number, date, customer ID, product number, quantity. | It stores IDs rather than nested `Customer`/`Product` objects because the table stores foreign keys and JDBC loads only the row needed. The database supplies the order number after insertion. |
| `model/OrderDetail.java` | A richer, joined view of an order for invoices/reports. | Adds customer email, product price, and calculated amount. One constructor calculates `price × quantity`; the other accepts SQL's calculated amount. Setters recalculate when price or quantity changes. It is deliberately not a direct table: it combines `orders`, `customers`, and `products`. |

### DTO layer: data shaped for output

A **DTO** (Data Transfer Object) is a small object that carries exactly the result a report or screen needs. These objects are mostly immutable: fields are `final` and only getters exist.

| File | Purpose | Why it exists |
|---|---|---|
| `dto/CustomerInvoice.java` | Groups a customer's order details and derives total amount, order count, highest-value order, and lowest-value order. | It moves invoice/statistic calculations out of the UI. Its constructor and `setOrderDetails` call one private method so derived values remain synchronized. Empty invoices safely produce zero/null values. It demonstrates streams: `map`, `reduce`, `max`, and `min`. |
| `dto/CustomerPurchase.java` | Customer ID, email, and aggregated spending. | Maps the customer-purchase analysis query without pretending that `totalPurchase` is a column in `customers`. |
| `dto/ProductSales.java` | Product number and total units sold. | Carries `SUM(o.quantity)` output for the sales report. |
| `dto/ProductRevenue.java` | Product number and total revenue. | Carries `SUM(price × quantity)` output for the revenue report. |
| `dto/MonthlySales.java` | `YearMonth` and monthly total sales. | Represents a grouped monthly report more clearly than returning a raw SQL date/string. |

### Exception layer: expected business failures

All exceptions below are unchecked because they extend `RuntimeException`. A method does not need a `throws` declaration, and the console can handle them at a menu boundary.

| File | Meaning | Why it extends its parent |
|---|---|---|
| `exception/BusinessException.java` | Base class for a domain/business or wrapped database failure; has message-only and message-with-cause constructors. | One catch type in the UI can handle the whole family. Keeping the cause preserves debugging information. |
| `exception/ValidationException.java` | A supplied value breaks a rule: blank email, invalid date range, negative stock, etc. | Lets services report invalid input consistently. |
| `exception/EntityNotFoundException.java` | A requested customer or product does not exist. | Makes “missing record” distinguishable from other rule failures. |
| `exception/InsufficientStockException.java` | Requested quantity exceeds stock. | Gives a precise failure for ordering. |
| `exception/InsufficientCreditException.java` | Customer credit cannot pay for the order. | Gives a precise failure for ordering. |

### Repository layer: JDBC and SQL

Repositories are the only application classes that should know SQL table/column names. Their implementations use **try-with-resources**, so connections, statements, and result sets are closed automatically. `PreparedStatement` is used whenever values come from users or parameters; `?` placeholders protect against SQL injection and handle type conversion.

| File | Contract/implementation | What it does and why |
|---|---|---|
| `repository/CustomerRepository.java` | Customer database contract. | Declares save/find/list/existence operations and `updateCredit(Connection, ...)`. Receiving a `Connection` is intentional: order placement needs this update in the caller's transaction. |
| `repository/CustomerRepositoryImpl.java` | JDBC implementation for customers. | Inserts with PostgreSQL `RETURNING customer_id`, maps rows to `Customer`, supports login lookup, list/existence checks, and updates credit. Each SQL error becomes `BusinessException`, so higher layers are not forced to understand `SQLException`. |
| `repository/ProductRepository.java` | Product database contract. | Declares create, find/filter, existence, and transaction-aware stock update operations. |
| `repository/ProductRepositoryImpl.java` | JDBC implementation for products. | Queries all/in-stock/price-range/minimum-stock products; inserts products; updates stock on a supplied transaction connection. Private mapping removes repeated `ResultSet` extraction. |
| `repository/OrderRepository.java` | Order database contract. | Declares order insertion inside a supplied transaction, basic order searches, date filters, and joined `OrderDetail` queries. Some methods (`findById`, `findAll`, `findByDateRange`, `findAllOrderDetails`) are available for future features but are not currently called by a service/UI flow. |
| `repository/OrderRepositoryImpl.java` | JDBC implementation for orders. | Uses `RETURNING order_no` when inserting. It has separate queries for all customer history and strict before/after date filters; range filters include both endpoints. Join queries create `OrderDetail` for invoices and reports. |
| `repository/AnalysisRepository.java` | Report-query contract. | Defines aggregate report operations rather than mixing report SQL into normal product/order repositories. |
| `repository/AnalysisRepositoryImpl.java` | JDBC implementation for reports. | Uses `JOIN`, `LEFT JOIN`, `GROUP BY`, `HAVING`, `SUM`, `COALESCE`, and PostgreSQL `DATE_TRUNC`. `LEFT JOIN` plus `COALESCE(..., 0)` includes customers/products that have no orders. Queries sort descending before service methods select the first nonzero result as best/highest. |

### Service layer: rules and use cases

| File | Contract/implementation | What it does and why |
|---|---|---|
| `service/CustomerService.java` | Customer use-case contract. | Defines registration, lookup, login, and listing without exposing SQL. |
| `service/CustomerServiceImpl.java` | Customer rules. | Rejects null/blank fields and negative credit, checks email uniqueness, trims email, then delegates saving. Login returns `Optional<Customer>` instead of `null`: an empty `Optional` means credentials did not match. |
| `service/ProductService.java` | Product use-case contract. | Defines product creation, lookup, listing, and search operations. |
| `service/ProductServiceImpl.java` | Product rules. | Requires nonblank/unique product number, positive price, and nonnegative stock; trims product number. Validates price-range order and minimum stock before repository calls. Null price limits currently become zero and `999999999.99`, which supports a broad programmatic search but the console requires both inputs. |
| `service/OrderService.java` | Order/invoice use-case contract. | Defines placing orders, customer history/date filters, invoice creation, and detailed order retrieval. |
| `service/OrderServiceImpl.java` | Order rules and transaction coordinator. | Validates every order condition, calculates amount using `BigDecimal`, opens a JDBC transaction, decrements stock and credit, creates the order, commits, or rolls back on any error. It verifies customers before history/detail access and assembles `CustomerInvoice` from a customer plus joined order details. This is the most important service because it coordinates multiple repositories atomically. |
| `service/AnalysisService.java` | Analysis use-case contract. | Defines report methods and `Optional` results for the best seller/highest revenue product. |
| `service/AnalysisServiceImpl.java` | Analysis rules. | Validates nonnegative purchase threshold and valid date ranges. It delegates aggregations to the analysis repository, then takes the first positive item from already-descending lists for “best” results. |

### Utility/infrastructure layer

| File | Purpose | Why it is separate |
|---|---|---|
| `util/DatabaseConnectionUtil.java` | Loads `db.properties`, loads the PostgreSQL driver in a static initializer, validates required values, provides `getConnection()`, and exposes `setCredentials` for overriding configuration. | JDBC connection setup is shared infrastructure. A static utility is simple for a small program, although a larger application would normally use a connection pool and injected configuration. |

## Important Java concepts demonstrated

- **Packages:** `org.example.service` and similar group related classes and avoid name clashes.
- **Classes and objects:** `new Customer(...)` creates an object; its fields hold state.
- **Encapsulation:** fields are `private`; getters/setters provide controlled access.
- **Inheritance:** specific exceptions extend `BusinessException`, which extends `RuntimeException`.
- **Polymorphism:** a `CustomerRepository` variable can point to a `CustomerRepositoryImpl` object.
- **Collections:** `List<Product>` represents a variable-length set of results.
- **`Optional`:** expresses “a record may not exist” without returning `null`.
- **`BigDecimal`:** handles monetary arithmetic accurately.
- **Java time API:** `LocalDate` represents a date without time-of-day; `YearMonth` represents a calendar month.
- **JDBC:** `Connection` talks to the database; `PreparedStatement` executes parameterized SQL; `ResultSet` holds returned rows.
- **Transactions:** `setAutoCommit(false)`, `commit()`, and `rollback()` make a multi-step operation all-or-nothing.

## How the report queries work

- Customer purchase: groups orders by customer and sums current `product.price × order.quantity`.
- Product sales: groups orders by product and sums quantities.
- Product revenue: groups orders by product and sums price × quantity.
- Date analysis: joins orders/customers/products for detailed rows between inclusive start and end dates.
- Monthly sales: PostgreSQL `DATE_TRUNC('month', order_date)` groups order amounts by month.

One subtle design consequence: reports and invoices use the **current** price from `products`, not the price at the moment of the order. If a product price later changes, historical invoice/revenue values change too. A production system normally stores `unit_price` on each order line to preserve history.

## Setup and running

1. Install Java 8+ (the project compiles with Java 8 settings), Maven, and PostgreSQL.
2. Create the PostgreSQL database named by `db.url` in `db.properties` (currently `customer_order_db`) and use credentials appropriate to your machine.
3. Run `schema.sql`, then `seed.sql`, against that database.
4. From the project root, run `mvn compile` and start `org.example.Main` from an IDE, or run the compiled class with Maven's resolved classpath/your IDE configuration.

`mvn test` currently succeeds but reports **“No tests to run”** because `src/test` has not been created yet. Good first tests would cover service validation, `CustomerInvoice` totals, and the successful/failed order transaction.

## Design strengths and next improvements

The project is well suited for learning because it visibly separates responsibilities, protects data both in Java and SQL, uses parameterized queries, and makes ordering atomic.

Before treating it as production-ready, improve these areas:

- Hash passwords with BCrypt/Argon2; never store or query plain-text passwords.
- Put database credentials outside version control and use environment-based configuration.
- Implement actual roles/authentication for admin functions.
- Store the product unit price in `orders` (or in an `order_items` table) to preserve historical invoices.
- Prevent concurrent overselling: the current read-then-update stock check can race when two orders happen simultaneously. Use conditional updates/row locking and verify updated row counts.
- Add a connection pool, logging, tests, email-format validation, and a `README` with exact run commands.
- Consider a more normalized `orders` (header) + `order_items` (many products) schema if one checkout should contain multiple products.

## Suggested learning path

1. Read `Main.java` and `ConsoleUI.java` to see program flow.
2. Read the three model classes and practice creating objects in a small Java program.
3. Compare a repository interface with its `Impl` class to learn abstraction and JDBC mapping.
4. Trace `placeOrder` line-by-line and learn transactions.
5. Read `schema.sql` alongside repository queries, then add a small feature such as product update or customer password change.

This structure is not the only way to write Java, but it is a strong foundation: each layer has a focused reason to change, which makes the program easier to understand, test, and extend.
