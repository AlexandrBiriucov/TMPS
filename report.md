# Food Delivery: SOLID Refactoring Report
 
## 1. Project idea
 
A simple food delivery app: a **customer** orders **food** from a **restaurant**, the order is **placed**, the customer is **notified**, and the order details are **printed**.
 
## 2. What was done
 
| # | Change | Before | After |
|---|---|---|---|
| 1 | `Order` now holds a **list** of items | one `OrderItem` only | `List<OrderItem>`, immutable copy via `List.copyOf` |
| 2 | Total calculation | missing | `OrderItem.getSubTotal()` and `Order.getTotal()` |
| 3 | Money type | `float` | `BigDecimal` (exact, safe for prices) |
| 4 | Printing removed from `Order` | `Order.finalOrderDeatails()` printed itself | new `OrderPrinting` class |
| 5 | Notification abstraction | hardcoded `Notification` class | `Notifier` interface + `EmailNotifier` and `SMSNotifier` |
| 6 | Order workflow | empty `OrderService` | `OrderService.placeOrder(order)` coordinates notify + print |
| 7 | Dependency injection | none | `OrderService` receives `Notifier` and `OrderPrinting` through its constructor |
| 8 | `Main` role | built and printed everything | only creates objects, wires them, and starts the flow |
 
## 3. SOLID principles used
 
### S: Single Responsibility
Each class has one job:
- `Order`, `OrderItem`, `Customer`, `Food`: hold data (and compute their own totals)
- `OrderPrinting`: output formatting only
- `EmailNotifier`, `SMSNotifier`: sending one kind of notification each
- `OrderService`: coordinating the steps of placing an order
### O: Open/Closed
New notification channels (push, Telegram, ...) are added by **creating a new class** that implements `Notifier`. `OrderService` does not need to be edited.
 
### D: Dependency Inversion
`OrderService` depends on the `Notifier` **interface**, not on `EmailNotifier`. The concrete class is chosen in `Main` and injected through the constructor:
 
```java
OrderService service = new OrderService(new EmailNotifier(), new OrderPrinting());
```
 
Switching to SMS is a one-word change in `Main`: `new SMSNotifier()`.
 
### L: Liskov Substitution
`EmailNotifier` and `SMSNotifier` can replace each other anywhere a `Notifier` is expected, and `OrderService` works the same.
 
### I: Interface Segregation
`Notifier` has a single method, `notify(Order)`. Implementations are not forced to provide methods they do not need.
 
## 4. Class diagram
 
```mermaid
classDiagram
    direction LR
 
    class Customer {
        -String email
        -String name
        -String location
        +getEmail() String
        +getName() String
        +getLocation() String
    }
 
    class Food {
        -String name
        -BigDecimal price
        +getName() String
        +getPrice() BigDecimal
    }
 
    class Menu {
        ~List~Food~ MenuList
        +addItem(Food)
        +removeItem(Food)
        +printMenu()
    }
 
    class Restaurant {
        ~String name
        ~String location
        ~Menu menu
    }
 
    class OrderItem {
        -Food food
        -Integer quantity
        +getFood() Food
        +getQuantity() Integer
        +getSubTotal() BigDecimal
    }
 
    class Order {
        -Customer customer
        -Restaurant restaurant
        -List~OrderItem~ items
        +getCustomer() Customer
        +getRestaurant() Restaurant
        +getItems() List~OrderItem~
        +getTotal() BigDecimal
    }
 
    class Notifier {
        <<interface>>
        +notify(Order)
    }
 
    class EmailNotifier {
        +notify(Order)
    }
 
    class SMSNotifier {
        +notify(Order)
    }
 
    class OrderPrinting {
        +print(Order)
    }
 
    class OrderService {
        -Notifier notifier
        -OrderPrinting printer
        +placeOrder(Order)
    }
 
    Restaurant --> Menu
    Menu o-- Food
    OrderItem --> Food
    Order --> Customer
    Order --> Restaurant
    Order "1" *-- "1..*" OrderItem
 
    Notifier <|.. EmailNotifier
    Notifier <|.. SMSNotifier
 
    OrderService --> Notifier : uses (injected)
    OrderService --> OrderPrinting : uses (injected)
    OrderService ..> Order : processes
    Notifier ..> Order
    OrderPrinting ..> Order
```
 
## 5. Flow of `placeOrder`
 
```
Main --creates--> EmailNotifier, OrderPrinting
Main --injects--> OrderService(notifier, printer)
Main --calls----> orderService.placeOrder(order)
                    ├─ notifier.notify(order)   (Email or SMS, decided by Main)
                    └─ printer.print(order)
```
 

 
## 6. Conclusion

In this lab, I learned the theoretical concepts of the SOLID principles and applied some of them to develop a simple food delivery project. I gained a better understanding of how to organize classes, separate responsibilities, and reduce dependencies between components. By implementing these principles, I learned how to make the code more readable, maintainable, and easier to extend with new functionality. This lab helped me understand the importance of good object-oriented design when developing software projects.




# Food Delivery: Creational Design Patterns Report
 
## 1. Project idea
 
A simple food delivery app: a **customer** orders **food** from a **restaurant**, the order is **placed**, the customer is **notified**, and the order details are **printed**.

In this lab the project from the previous lab was extended with three **creational design patterns**: **Builder**, **Factory Method** and **Singleton**.
 
## 2. What was done
 
| # | Change | Before | After |
|---|---|---|---|
| 1 | Creating an `Order` | `new Order(customer, restaurant, items)` | `Order.Builder` with chained methods and `build()` |
| 2 | Order identification | none | every order gets a unique `OrderID` |
| 3 | Unique id generation | none | `OrderIdGenerator` as a **Singleton** |
| 4 | Choosing the notifier | `Main` wrote `new EmailNotifier()` | `NotificationFactory` + `EmailFactory` and `SMSFactory` |
| 5 | `OrderService` creation | `new OrderService(new EmailNotifier(), ...)` | `new OrderService(factory.create(), ...)` |
| 6 | `Restaurant` | fields only | added `getName()`, `getLocation()`, `getMenu()` |
| 7 | `OrderPrinting` | no id, no restaurant details | prints the order id, the restaurant and its menu |
| 8 | Singleton comparison | none | `SingletonEager` and `SingletonLazy` in the `test/` folder |
 
## 3. Creational patterns used
 
### Builder
`Order` is made of several parts (customer, restaurant, items). Instead of a long constructor, the nested class `Order.Builder` collects the parts with chained methods, and `build()` creates the final `Order`. The `Order` constructor is not public, so an order can only be created through the builder.

```java
Order order = new Order.Builder()
        .customer(customer1)
        .restaurant(restaurant1)
        .items(List.of(new OrderItem(item3, 2)))
        .build();
```

New fields (note, delivery address, fee) can be added later as new builder methods without changing existing code.

### Factory Method
`NotificationFactory` is an abstract class with the factory method `createNotifier()`. `EmailFactory` and `SMSFactory` override it and decide which `Notifier` is created. The code that uses the notifier never writes `new EmailNotifier()`.

```java
NotificationFactory factory = new EmailFactory();
OrderService orderService1 = new OrderService(factory.create(), new OrderPrinting());
```

Switching to SMS is a one-word change in `Main`: `new SMSFactory()`. A new channel is added by creating one new notifier and one new factory, and `OrderService` does not need to be edited.

### Singleton
Every order needs a unique id, so the whole application must share **one** counter. `OrderIdGenerator` has a private constructor and a static instance that is reached only through `getInstance()`. The `Order` constructor asks it for the next id.

```java
this.OrderID = OrderIdGenerator.getInstance().nextId();
```

In the `test/` folder two variants were compared: **eager** initialization (the object is created when the class is loaded) and **lazy** initialization (created on the first `getInstance()` call). `OrderIdGenerator` uses the lazy one.

### Other creational patterns (not used)
**Abstract Factory** creates families of related objects, **Prototype** creates objects by copying an existing one, and **Object Pool** reuses ready objects. They were not needed here, because there is only one product type and nothing expensive to create.
 
## 4. Class diagram
 
```mermaid
classDiagram
    direction LR
 
    class Customer {
        -String email
        -String name
        -String location
        +getEmail() String
        +getName() String
        +getLocation() String
    }
 
    class Food {
        -String name
        -BigDecimal price
        +getName() String
        +getPrice() BigDecimal
    }
 
    class Menu {
        ~List~Food~ MenuList
        +addItem(Food)
        +removeItem(Food)
        +printMenu()
    }
 
    class Restaurant {
        ~String name
        ~String location
        ~Menu menu
        +getName() String
        +getLocation() String
        +getMenu() Menu
    }
 
    class OrderItem {
        -Food food
        -Integer quantity
        +getFood() Food
        +getQuantity() Integer
        +getSubTotal() BigDecimal
    }
 
    class Order {
        -int OrderID
        -Customer customer
        -Restaurant restaurant
        -List~OrderItem~ items
        ~Order(Builder)
        +getId() int
        +getCustomer() Customer
        +getRestaurant() Restaurant
        +getItems() List~OrderItem~
        +getTotal() BigDecimal
    }

    class Builder {
        <<Builder>>
        -Customer customer
        -Restaurant restaurant
        -List~OrderItem~ items
        +customer(Customer) Builder
        +restaurant(Restaurant) Builder
        +items(List~OrderItem~) Builder
        +build() Order
    }

    class OrderIdGenerator {
        <<Singleton>>
        -OrderIdGenerator INSTANCE$
        -AtomicInteger counter
        -OrderIdGenerator()
        +getInstance()$ OrderIdGenerator
        +nextId() int
    }
 
    class Notifier {
        <<interface>>
        +notify(Order)
    }
 
    class EmailNotifier {
        +notify(Order)
    }
 
    class SMSNotifier {
        +notify(Order)
    }

    class NotificationFactory {
        <<abstract>>
        +create() Notifier
        #createNotifier()* Notifier
    }

    class EmailFactory {
        #createNotifier() Notifier
    }

    class SMSFactory {
        #createNotifier() Notifier
    }
 
    class OrderPrinting {
        +print(Order)
    }
 
    class OrderService {
        -Notifier notifier
        -OrderPrinting printer
        +placeOrder(Order)
    }
 
    Restaurant --> Menu
    Menu o-- Food
    OrderItem --> Food
    Order --> Customer
    Order --> Restaurant
    Order "1" *-- "1..*" OrderItem

    Builder --> Order : builds
    Order ..> OrderIdGenerator : gets id
 
    Notifier <|.. EmailNotifier
    Notifier <|.. SMSNotifier

    NotificationFactory <|-- EmailFactory
    NotificationFactory <|-- SMSFactory
    NotificationFactory ..> Notifier : creates
    EmailFactory ..> EmailNotifier
    SMSFactory ..> SMSNotifier
 
    OrderService --> Notifier : uses (injected)
    OrderService --> OrderPrinting : uses (injected)
    OrderService ..> Order : processes
    Notifier ..> Order
    OrderPrinting ..> Order
```
 
## 5. Flow of `placeOrder`
 
```
Main --creates--> EmailFactory
Main --calls----> factory.create()  ->  EmailNotifier
Main --injects--> OrderService(notifier, printer)
Main --builds---> Order.Builder ... .build()
                    └─ OrderIdGenerator.getInstance().nextId()
Main --calls----> orderService.placeOrder(order)
                    ├─ notifier.notify(order)
                    └─ printer.print(order)
```
 
## 6. Conclusion

In this lab, I learned the theoretical concepts of creational design patterns and applied three of them to develop a simple food delivery project. The Builder made the creation of an order clearer and easier to extend, the Factory Method removed the choice of a concrete notifier from the code that uses it, and the Singleton guaranteed that only one id generator exists, so order ids are never duplicated. I also compared eager and lazy initialization of a singleton. By combining these patterns with the SOLID principles from the previous lab, I learned how to separate the creation of objects from their usage, which makes the code more flexible, maintainable, and easier to extend with new functionality.






# Food Delivery: Structural Design Patterns Report
 
## 1. Project idea
 
A simple food delivery app: a **customer** orders **food** from a **restaurant**, the order is **checked and paid**, the order is **placed**, the customer is **notified**, and the order details are **printed**.

In this lab the project from the previous labs was extended with three **structural design patterns**: **Decorator**, **Facade** and **Adapter**. The Adapter connects the app to an external API (**Stripe**, used in test mode).
 
## 2. What was done
 
| # | Change | Before | After |
|---|---|---|---|
| 1 | `Food` | a plain class | `Food` **interface** + `FoodConcrete` (the basic dish) |
| 2 | Extras on a dish | none | `FoodDecorator` with `CheeseDecorator` (+2.00) and `BaconDecorator` (+3.00) |
| 3 | Placing an order | `Main` called `orderService.placeOrder(order)` | `Main` calls one method: `CheckoutFacade.checkout(order)` |
| 4 | Order validation | none | `OrderValidator.orderCheck(order)` |
| 5 | Restaurant confirmation | none | `Restaurant.sendResponse()` (simulated acceptance) |
| 6 | Payment | none | `PaymentService` interface with `CardPayment`, `AtDoorPayment` and `PaymentAdapter` |
| 7 | External API | none | `StripePaymentGateway` uses the Stripe Java SDK (test mode, key from `STRIPE_SECRET_KEY`) |
| 8 | Money for Stripe | `BigDecimal` in euros | converted to `long` cents inside the adapter |
| 9 | Build | plain `javac` | `pom.xml` (Maven) with the `stripe-java` dependency |
| 10 | `Main` role | created `OrderService` and placed the order | creates the objects, wires them, and calls `checkout` |
 
## 3. Structural patterns used
 
### Decorator
Customers want extras on a dish (cheese, bacon). Creating a subclass for every combination (`CheeseSteak`, `BaconCheeseSteak`, ...) would produce too many classes. Instead, `Food` became an interface and `FoodConcrete` is the basic dish. The abstract `FoodDecorator` also implements `Food`, holds another `Food` inside, and passes the calls to it. `CheeseDecorator` and `BaconDecorator` override `getPrice()` and add their own price.

```java
Food steak = new FoodConcrete("Steak", BigDecimal.valueOf(13.50));
steak = new CheeseDecorator(steak);   // 13.50 + 2.00 = 15.50
steak = new BaconDecorator(steak);    // 15.50 + 3.00 = 18.50
```

A decorated food is still a `Food`, so `Menu`, `OrderItem` and `Order` work with it without any change, and decorators can be stacked in any order. A new extra (egg, sauce) is one new class.

### Facade
Placing an order now takes several steps: validate the order, ask the restaurant, take the payment, then notify the customer and print the order. Without a facade, `Main` would have to know all the steps and their order. `CheckoutFacade` hides them behind one method:

```java
boolean successful = checkoutFacade.checkout(order);
```

Inside, the facade stops and returns `false` as soon as a step fails (validation, restaurant, payment), and only a fully paid order reaches `OrderService.placeOrder`. Its dependencies (`PaymentService`, `OrderValidator`, `OrderService`) are passed through the constructor.

### Adapter
The Stripe SDK has its own API: `StripeClient`, `PaymentIntent`, amounts as `long` cents, and `StripeException`. Our app expects a simple `PaymentService` with `boolean pay(BigDecimal total)`. `PaymentAdapter` implements `PaymentService` and wraps `StripePaymentGateway`, which talks to Stripe in test mode (EUR, test card `pm_card_visa`, secret key read from the environment variable `STRIPE_SECRET_KEY`, so no key is stored in the code). The adapter:
- converts the total from euros to cents (`total * 100`, `longValueExact()`),
- calls `createPayment(amountInCents)`,
- turns a `StripeException` into `false`.

```java
PaymentService paymentService = new PaymentAdapter(new StripePaymentGateway());
```

The rest of the app only sees `PaymentService`, so `CardPayment`, `AtDoorPayment` and `PaymentAdapter` can replace each other. Changing the payment method is a one-line change in `Main`, and `CheckoutFacade` is not edited.

### Other structural patterns (not used)
**Bridge** separates an abstraction from its implementation, **Composite** treats a group of objects like one object (tree structures), **Flyweight** shares common data between many small objects, and **Proxy** controls access to another object. They were not needed in this project, because there is no tree structure, no large number of identical objects, and no access control.
 
## 4. Class diagrams

The full design is split into five smaller diagrams, one for each part of the project.

### 4.1 Domain model (with Builder and Singleton)

```mermaid
classDiagram
    direction LR

    class Customer {
        -String email
        -String name
        -String location
        +getEmail() String
        +getName() String
        +getLocation() String
    }

    class Restaurant {
        ~String name
        ~String location
        ~Menu menu
        +getName() String
        +getLocation() String
        +getMenu() Menu
        +sendResponse() boolean
    }

    class Menu {
        ~List~Food~ MenuList
        +addItem(Food)
        +removeItem(Food)
        +printMenu()
    }

    class Food {
        <<interface>>
        +getName() String
        +getPrice() BigDecimal
    }

    class OrderItem {
        -Food food
        -Integer quantity
        +getFood() Food
        +getQuantity() Integer
        +getSubTotal() BigDecimal
    }

    class Order {
        -int OrderID
        -Customer customer
        -Restaurant restaurant
        -List~OrderItem~ items
        ~Order(Builder)
        +getId() int
        +getTotal() BigDecimal
    }

    class Builder {
        <<Builder>>
        +customer(Customer) Builder
        +restaurant(Restaurant) Builder
        +items(List~OrderItem~) Builder
        +build() Order
    }

    class OrderIdGenerator {
        <<Singleton>>
        -OrderIdGenerator INSTANCE$
        -AtomicInteger counter
        -OrderIdGenerator()
        +getInstance()$ OrderIdGenerator
        +nextId() int
    }

    Restaurant --> Menu
    Menu o-- Food
    OrderItem --> Food
    Order --> Customer
    Order --> Restaurant
    Order "1" *-- "1..*" OrderItem
    Builder --> Order : builds
    Order ..> OrderIdGenerator : gets id
```

### 4.2 Decorator (food extras)

```mermaid
classDiagram
    direction TB

    class Food {
        <<interface>>
        +getName() String
        +getPrice() BigDecimal
    }

    class FoodConcrete {
        -String name
        -BigDecimal price
        +getName() String
        +getPrice() BigDecimal
    }

    class FoodDecorator {
        <<abstract>>
        ~Food food
        +getName() String
        +getPrice() BigDecimal
    }

    class CheeseDecorator {
        +getPrice() BigDecimal
    }

    class BaconDecorator {
        +getPrice() BigDecimal
    }

    class OrderItem {
        -Food food
        -Integer quantity
    }

    Food <|.. FoodConcrete
    Food <|.. FoodDecorator
    FoodDecorator <|-- CheeseDecorator
    FoodDecorator <|-- BaconDecorator
    FoodDecorator o-- Food : wraps
    OrderItem --> Food
```

### 4.3 Notification (Factory Method) and order placing

```mermaid
classDiagram
    direction TB

    class NotificationFactory {
        <<abstract>>
        +create() Notifier
        #createNotifier()* Notifier
    }

    class EmailFactory {
        #createNotifier() Notifier
    }

    class SMSFactory {
        #createNotifier() Notifier
    }

    class Notifier {
        <<interface>>
        +notify(Order)
    }

    class EmailNotifier {
        +notify(Order)
    }

    class SMSNotifier {
        +notify(Order)
    }

    class OrderService {
        -Notifier notifier
        -OrderPrinting printer
        +placeOrder(Order)
    }

    class OrderPrinting {
        +print(Order)
    }

    class Order

    NotificationFactory <|-- EmailFactory
    NotificationFactory <|-- SMSFactory
    NotificationFactory ..> Notifier : creates
    Notifier <|.. EmailNotifier
    Notifier <|.. SMSNotifier
    OrderService --> Notifier : uses (injected)
    OrderService --> OrderPrinting : uses (injected)
    OrderService ..> Order : processes
    Notifier ..> Order
    OrderPrinting ..> Order
```

### 4.4 Payment (Adapter)

```mermaid
classDiagram
    direction LR

    class PaymentService {
        <<interface>>
        +pay(BigDecimal) boolean
    }

    class CardPayment {
        +pay(BigDecimal) boolean
    }

    class AtDoorPayment {
        +pay(BigDecimal) boolean
    }

    class PaymentAdapter {
        <<Adapter>>
        -StripePaymentGateway gateway
        +pay(BigDecimal) boolean
    }

    class StripePaymentGateway {
        <<Adaptee>>
        -StripeClient client
        +createPayment(long) boolean
    }

    PaymentService <|.. CardPayment
    PaymentService <|.. AtDoorPayment
    PaymentService <|.. PaymentAdapter
    PaymentAdapter --> StripePaymentGateway : adapts
```

### 4.5 Checkout (Facade)

```mermaid
classDiagram
    direction LR

    class CheckoutFacade {
        <<Facade>>
        -PaymentService paymentService
        -OrderValidator orderValidator
        -OrderService orderService
        +checkout(Order) boolean
    }

    class OrderValidator {
        +orderCheck(Order) boolean
    }

    class PaymentService {
        <<interface>>
        +pay(BigDecimal) boolean
    }

    class OrderService {
        +placeOrder(Order)
    }

    class Order

    CheckoutFacade --> OrderValidator : uses (injected)
    CheckoutFacade --> PaymentService : uses (injected)
    CheckoutFacade --> OrderService : uses (injected)
    CheckoutFacade ..> Order : checks out
```
 
## 5. Flow of `checkout`
 
```
Main --creates--> StripePaymentGateway
Main --creates--> PaymentAdapter(gateway)          (a PaymentService)
Main --creates--> CheckoutFacade(paymentService, validator, orderService)
Main --calls----> checkoutFacade.checkout(order)
                    ├─ orderValidator.orderCheck(order)      (false -> stop)
                    ├─ restaurant.sendResponse()             (false -> stop)
                    ├─ paymentService.pay(order.getTotal())  (false -> stop)
                    │     └─ PaymentAdapter: euros -> cents -> StripePaymentGateway.createPayment(cents)
                    └─ orderService.placeOrder(order)
                          ├─ notifier.notify(order)
                          └─ printer.print(order)
```
 
## 6. Conclusion

In this lab, I learned the theoretical concepts of structural design patterns and applied three of them to develop a simple food delivery project. The Decorator made it possible to add extras to a dish without creating a subclass for every combination, the Facade hid the steps of the checkout behind one method, and the Adapter allowed the app to use the Stripe API through the same simple payment interface as the other payment methods. Working with a real external API showed me why an adapter is useful: the rest of the code does not depend on the details of a third-party library, so it can be replaced or extended easily. By combining these patterns with the SOLID principles and the creational patterns from the previous labs, I learned how to organize classes and their relationships so that the code stays flexible, maintainable, and easier to extend with new functionality.

# Food Delivery: Behavioral Design Patterns Report

## 1. Project idea

A simple food delivery app: a **customer** orders **food** from a **restaurant**, the order is **validated**, **paid**, **prepared** and **delivered**, and everybody involved (customer, kitchen, courier) is **informed** at every step.

In this lab the project from Labs 1 and 2 was extended with three **behavioral design patterns**: **State**, **Observer** and **Chain of Responsibility**. They are not separate demos: one checkout passes through all three of them, plus the Facade, Adapter, Builder, Decorator and Factory Method from the earlier labs.

## 2. What was done

| # | Change | Before | After |
|---|---|---|---|
| 1 | Order status | none, an order was just data | `Order` is the **State context**: it holds an `OrderState` and delegates `pay()`, `advance()` and `cancel()` to it |
| 2 | States | none | `CreatedState`, `PaidState`, `PreparingState`, `DeliveringState`, `DeliveredState`, `CancelledState` |
| 3 | Order of the states | none | `OrderLifecycle` (built with a Builder) lists the steps; states ask it for their successor |
| 4 | Notifications | `OrderService` called one `Notifier.notify(order)` | `OrderEventPublisher` (**subject**) notifies every subscribed `OrderObserver` after each state change |
| 5 | Notifiers | `EmailNotifier`, `SMSNotifier` with `notify(Order)` | they are now **observers** (`Notifier extends OrderObserver`), still created by the Lab 1 factories |
| 6 | New listeners | none | `KitchenDisplay` (ticket on PAID) and `CourierDispatcher` (courier on PREPARING) |
| 7 | Validation | `OrderValidator.orderCheck` with a long `if` ladder and a duplicated loop | a **chain** of `OrderHandler`s, one rule each |
| 8 | Restaurant check | hard-coded inside the facade | `RestaurantAvailableHandler` in the chain |
| 9 | New rules | none | `OrderStatusHandler` (only CREATED orders can be checked out) and `MinimumAmountHandler` (min. 10.00) |
| 10 | Failed payment | checkout just returned `false` | the order is cancelled, and observers are told |
| 11 | `Main` | one checkout | five scenarios with labelled console output; uses Stripe if `STRIPE_SECRET_KEY` is set, otherwise `CardPayment` |
| 12 | Tests | 5 test classes | + `StateTest`, `ObserverTest`, `ChainTest`, `BehavioralInteractionTest` (33 tests in total) |

New packages:

```
fooddelivery/
  Main.java      client code: builds the objects, wires them, runs the demo
  model/         domain: Order (State context), Customer, Food, Menu, Restaurant, ...
  state/         OrderState, AbstractOrderState, 6 concrete states, OrderLifecycle
  observer/      OrderObserver, OrderSubject, OrderEventPublisher, OrderStatusEvent, KitchenDisplay, CourierDispatcher
  validation/    OrderHandler, BaseOrderHandler, ValidationResult, 5 concrete handlers
  notification/  Notifier (an observer) + Factory Method from Lab 1
  service/ payment/ external/ decorator/ printing/ util/   (Labs 1-2)
```

## 3. Behavioral patterns used

### State
An order behaves differently depending on where it is in its life: a new order can be paid but not sent to the courier, a paid order can still be cancelled, an order that is already cooking cannot. Without the pattern this would be a `status` field and a `switch` in every method.

- **Context:** `Order`. It keeps the current `OrderState` and only delegates: `pay()` -> `state.pay(this)`.
- **State interface:** `OrderState` with `pay`, `advance`, `cancel`, `getName`, `isFinal`. Each action **returns** the next state, so only `Order` can change its own state.
- **Concrete states:** `AbstractOrderState` refuses every action by default (throws `IllegalStateException`), and each concrete state overrides only what it allows:

| State | pay | advance | cancel |
|---|---|---|---|
| CREATED | -> PAID | refused | -> CANCELLED |
| PAID | refused | -> PREPARING | -> CANCELLED |
| PREPARING | refused | -> DELIVERING | refused |
| DELIVERING | refused | -> DELIVERED | refused |
| DELIVERED / CANCELLED | refused | refused | refused |

States do not create their successor with `new`. They ask the order's `OrderLifecycle` (`nextAfter(this)`). This is what keeps the pattern **open for extension**: to add a `ReadyForPickupState` between PREPARING and DELIVERING, you write one new class and list it in a lifecycle, and no existing state changes. `StateTest.newStateIsAddedWithANewClassAndALifecycleOnly` does exactly this.

### Observer
Many parts of the system care about an order changing state: the customer (e-mail, SMS), the kitchen, the courier service. The order should not know about any of them.

- **Subject interface:** `OrderSubject` with `subscribe`, `unsubscribe`, `notifyObservers`.
- **Concrete subject:** `OrderEventPublisher` keeps the list of observers. `Order` receives it through its Builder (`.events(publisher)`) and calls `notifyObservers(new OrderStatusEvent(order, from, to))` after every transition.
- **Observer interface:** `OrderObserver.onStatusChanged(OrderStatusEvent)`.
- **Concrete observers:** `EmailNotifier`, `SMSNotifier` (every change), `KitchenDisplay` (prints a ticket on PAID, removes it on PAID -> CANCELLED), `CourierDispatcher` (assigns a courier on PREPARING, frees them on DELIVERED).

Observers can join and leave **at runtime**: in the demo the SMS observer unsubscribes after the order starts cooking, and the following changes are only sent by e-mail. A new listener (push notification, analytics) is just a new class that implements `OrderObserver`.

### Chain of Responsibility
Before checkout, an order must pass several independent checks. Previously they were all in one method of `OrderValidator`. Now each check is one handler, and the handlers are linked into a chain:

```java
OrderHandler validationChain = new NotEmptyHandler();
validationChain.setNext(new OrderStatusHandler())
        .setNext(new ItemQuantityHandler())
        .setNext(new RestaurantAvailableHandler())
        .setNext(new MinimumAmountHandler(new BigDecimal("10.00")));
```

- **Handler interface:** `OrderHandler` with `setNext` and `handle(Order) -> ValidationResult`.
- **Base handler:** `BaseOrderHandler.handle` runs the handler's own `check`. If it fails, the chain stops with the reason; otherwise the order is passed to the next handler.
- **Concrete handlers:** `NotEmptyHandler`, `OrderStatusHandler`, `ItemQuantityHandler`, `RestaurantAvailableHandler`, `MinimumAmountHandler`.

`CheckoutFacade` only sees the first `OrderHandler`; it does not know how many handlers there are or what they check. A new rule is a new class added to the chain in `Main` (see `ChainTest.newHandlerIsAddedWithoutEditingExistingOnes`).

### How the patterns interact
`OrderStatusHandler` asks the **State** (`order.getStatus()`) whether the order may be checked out, so a cancelled or already paid order is stopped by the **Chain** before it can be charged twice. Each **State** transition is broadcast to the **Observers**. The whole sequence is started by the **Facade** from Lab 2, payment goes through the **Adapter**, and the order is created with the **Builder** and contains **Decorated** food.

### Other behavioral patterns (not used)
Strategy (pricing/discounts) and Command (cart actions with undo) were considered. The three chosen patterns fit existing problems in the project better: an order with no status, a single hard-coded notifier, and a long validation method.

## 4. Class diagrams

### 4.1 State

```mermaid
classDiagram
    direction LR
    class Order {
        -OrderState state
        -OrderLifecycle lifecycle
        -OrderSubject events
        +pay()
        +advance()
        +cancel()
        +getStatus() String
        -transitionTo(OrderState)
    }
    class OrderState {
        <<interface>>
        +getName() String
        +pay(Order) OrderState
        +advance(Order) OrderState
        +cancel(Order) OrderState
        +isFinal() boolean
    }
    class AbstractOrderState {
        <<abstract>>
        #nextStep(Order) OrderState
        #refuse(Order, String) IllegalStateException
    }
    class OrderLifecycle {
        +initial() OrderState
        +nextAfter(OrderState) OrderState
        +cancelled() OrderState
        +standard()$ OrderLifecycle
    }
    Order o--> OrderState : current
    Order --> OrderLifecycle
    OrderState <|.. AbstractOrderState
    AbstractOrderState <|-- CreatedState
    AbstractOrderState <|-- PaidState
    AbstractOrderState <|-- PreparingState
    AbstractOrderState <|-- DeliveringState
    AbstractOrderState <|-- DeliveredState
    AbstractOrderState <|-- CancelledState
    OrderLifecycle o--> OrderState : steps
```

### 4.2 Observer

```mermaid
classDiagram
    direction LR
    class OrderSubject {
        <<interface>>
        +subscribe(OrderObserver)
        +unsubscribe(OrderObserver)
        +notifyObservers(OrderStatusEvent)
    }
    class OrderObserver {
        <<interface>>
        +onStatusChanged(OrderStatusEvent)
    }
    class OrderStatusEvent {
        <<record>>
        +order() Order
        +from() String
        +to() String
    }
    class Notifier {
        <<interface>>
    }
    OrderSubject <|.. OrderEventPublisher
    OrderEventPublisher o--> OrderObserver : observers
    OrderObserver <|-- Notifier
    Notifier <|.. EmailNotifier
    Notifier <|.. SMSNotifier
    OrderObserver <|.. KitchenDisplay
    OrderObserver <|.. CourierDispatcher
    NotificationFactory <|-- EmailFactory
    NotificationFactory <|-- SMSFactory
    NotificationFactory ..> Notifier : creates
    Order --> OrderSubject : announces changes
    OrderObserver ..> OrderStatusEvent
```

### 4.3 Chain of Responsibility and the Facade

```mermaid
classDiagram
    direction LR
    class OrderHandler {
        <<interface>>
        +setNext(OrderHandler) OrderHandler
        +handle(Order) ValidationResult
    }
    class BaseOrderHandler {
        <<abstract>>
        -OrderHandler next
        +handle(Order) ValidationResult
        #check(Order)* ValidationResult
    }
    class ValidationResult {
        <<record>>
        +valid() boolean
        +reason() String
    }
    class CheckoutFacade {
        -PaymentService paymentService
        -OrderHandler validationChain
        -OrderService orderService
        +checkout(Order) boolean
    }
    OrderHandler <|.. BaseOrderHandler
    BaseOrderHandler o--> OrderHandler : next
    BaseOrderHandler <|-- NotEmptyHandler
    BaseOrderHandler <|-- OrderStatusHandler
    BaseOrderHandler <|-- ItemQuantityHandler
    BaseOrderHandler <|-- RestaurantAvailableHandler
    BaseOrderHandler <|-- MinimumAmountHandler
    CheckoutFacade --> OrderHandler
    CheckoutFacade --> PaymentService
    CheckoutFacade --> OrderService
    OrderHandler ..> ValidationResult
```

## 5. Flow of `checkout` (one path through all patterns)

```
Main --calls--> checkoutFacade.checkout(order)                       [Facade]
                  ├─ validationChain.handle(order)                     [Chain of Responsibility]
                  │     NotEmpty -> OrderStatus -> ItemQuantity -> RestaurantAvailable -> MinimumAmount
                  │     (any handler fails -> stop, nothing is charged, state stays CREATED)
                  ├─ paymentService.pay(total)                         [Adapter -> Stripe, or CardPayment]
                  │     (declined -> order.cancel(): CREATED -> CANCELLED, observers notified)
                  ├─ order.pay()                                       [State] CREATED -> PAID
                  │     └─ events.notifyObservers(...)                 [Observer] Email, SMS, Kitchen
                  └─ orderService.placeOrder(order)
                        ├─ printer.print(order)
                        └─ order.advance()                             [State] PAID -> PREPARING
                              └─ events.notifyObservers(...)           [Observer] Email, SMS, Courier
```

The demo in `Main` then continues the same order: SMS unsubscribes, `advance()` twice (DELIVERING, DELIVERED), and a `cancel()` on the delivered order is refused by the state. It also shows two orders rejected by the chain (total too small, quantity 0) and a cancelled order that cannot be checked out.

## 6. Conclusion

State removed status checks from the order and made illegal actions impossible. Observer decoupled the order from everybody who reacts to it, and listeners can be added or removed at runtime. Chain of Responsibility turned one long validation method into small rules that can be added or reordered. All three are used through interfaces (`OrderState`, `OrderObserver`/`OrderSubject`, `OrderHandler`), and each can be extended by adding a class, as the tests show.
