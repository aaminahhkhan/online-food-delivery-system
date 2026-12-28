# Online Food Delivery System

Semester project for **Object Oriented Analysis & Design** (7th Semester Morning, 2023-27)
Department of Software Engineering, Government College University, Faisalabad
Submitted to: Ma'am Rizwana Usman · **Group 3**

A small food delivery system written in Java. Customers fill a cart, place an order and pay. A restaurant manager accepts or rejects the order, and the system assigns a free rider. Data is kept in memory, so nothing is saved when the program closes.

## Group members

| Member | Roll no. | Role |
| --- | --- | --- |
| Saim | 232650 | Prototype, demo, integration test |
| Ali Rayyan | 232660 | Restaurant, rider and notifications |
| Amina Khan | 232655 | Domain model and analysis |
| Atiqua Abrar | 232666 | Payments and Place Order |

## What works

Two use cases run end to end:

- **UC-01 Place Order**: cart check, minimum order, address, item availability, payment (cash on delivery or simulated online payment), order saved as Placed, restaurant notified.
- **UC-02 Accept or Reject Order**: the manager accepts or rejects. Accepting assigns a free rider. Rejecting or timing out (10 minutes) refunds an online payment.

### Business rules used in the code

| Rule | Meaning |
| --- | --- |
| BR-01 | Minimum order is Rs. 300, before the delivery fee |
| BR-02 | A cart holds items from one restaurant only |
| BR-03 | Quantity of one item is 1 to 20 |
| BR-05 | An order with no restaurant reply in 10 minutes is cancelled |
| BR-06 | Cancelled or rejected online payments are refunded |
| BR-07 | A rider can hold only one active order |
| BR-08 | Cash on delivery only up to Rs. 5,000 (fee included) |
| BR-10 | Flat delivery fee, default Rs. 100 |

## Design patterns

- **Strategy**: `PaymentStrategy` with cash on delivery and online payment classes.
- **Factory**: `PaymentFactory` creates the right payment strategy.
- **Observer**: `OrderEvents` publishes order changes to listeners such as `ConsoleNotifier`.

## Requirements

- Java 17
- Maven 3.9 or newer

## How to run

Run the tests:

```
mvn test
```

Compile and run the demo:

```
mvn compile
java -cp target/classes com.group3.fooddelivery.app.Main
```

## Project structure

```
src/main/java/com/group3/fooddelivery/
    app/        Main demo
    domain/     Cart, CartItem, Order, OrderItem, Customer, Rider, Restaurant, MenuItem, Payment
    service/    PlaceOrderService, RestaurantOrderService, RiderAssigner
    payment/    PaymentStrategy, PaymentFactory, payment classes
    notify/     OrderEvents, OrderListener, ConsoleNotifier
src/test/       Unit tests and the integration test
prototype/      Clickable prototype (open prototype/index.html in a browser)
docs/diagrams/  Class diagrams (PlantUML source and images)
```

## Prototype

Open `prototype/index.html` in Chrome or Edge. It is a clickable mock-up built with HTML, CSS and JavaScript. It has 9 screens: login, restaurants, menu, cart, checkout, tracking, restaurant orders, rider and rating. It does not call the Java code.

## Documentation

The full report (problem statement, requirements, use cases, diagrams, verification, design patterns, testing and traceability matrix) is submitted as a separate PDF: `Group3_OnlineFoodDeliverySystem_Report.pdf`.

## Known limitations

- Data is stored in memory only.
- The payment gateway is simulated, and no card details are stored.
- Order tracking is by status only. There is no live GPS map.
- Registration, login, ratings and the administrator functions are designed in the report but not implemented in code.

## Git workflow

Each member commits from their own GitHub account. To see the contribution of each member:

```
git shortlog -sn --all --no-merges
```
