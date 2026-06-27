# book-shop

A small Spring Boot (MVC) web app for a bookshop: browse a catalog, place an
order, and view order history. Built with Spring MVC + Thymeleaf, no
database required (in-memory storage).

## Tech stack

- Java 17
- Spring Boot 3.2 (Spring Web, Spring MVC, Thymeleaf)
- Maven

## Running the app

```
mvn spring-boot:run
```

Then open http://localhost:8080/menu in a browser.

## Running the tests

```
mvn test
```

## The task

QA has reported that order totals sometimes come out wrong: a customer's
order is occasionally charged more than it should be. The bug only shows
up after the app has been running for a little while and a few orders
have already gone through — a single order placed on its own, right
after the app starts, looks fine.

Reproduce it, find the root cause, and fix it. You can use the included
test in `src/test/java/com/bookshop/OrderServiceTest.java` to confirm
your fix (`mvn test`), but try to explain *why* the bug happens, not just
that the test passes afterward.

The project structure follows a standard layered MVC architecture:

```
controller/   -> handles HTTP requests, picks views
service/      -> business logic (pricing, discounts, order placement)
repository/   -> in-memory data access
model/        -> domain objects (Book, Order, OrderItem)
```
