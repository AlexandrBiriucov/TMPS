package fooddelivery;

import java.math.BigDecimal;
import java.util.List;

import fooddelivery.decorator.BaconDecorator;
import fooddelivery.decorator.CheeseDecorator;
import fooddelivery.external.StripePaymentGateway;
import fooddelivery.model.Customer;
import fooddelivery.model.Food;
import fooddelivery.model.FoodConcrete;
import fooddelivery.model.Menu;
import fooddelivery.model.Order;
import fooddelivery.model.OrderItem;
import fooddelivery.model.Restaurant;
import fooddelivery.notification.EmailFactory;
import fooddelivery.notification.SMSFactory;
import fooddelivery.observer.CourierDispatcher;
import fooddelivery.observer.KitchenDisplay;
import fooddelivery.observer.OrderEventPublisher;
import fooddelivery.observer.OrderObserver;
import fooddelivery.observer.OrderSubject;
import fooddelivery.payment.CardPayment;
import fooddelivery.payment.PaymentAdapter;
import fooddelivery.payment.PaymentService;
import fooddelivery.printing.OrderPrinting;
import fooddelivery.service.CheckoutFacade;
import fooddelivery.service.OrderService;
import fooddelivery.validation.ItemQuantityHandler;
import fooddelivery.validation.MinimumAmountHandler;
import fooddelivery.validation.NotEmptyHandler;
import fooddelivery.validation.OrderHandler;
import fooddelivery.validation.OrderStatusHandler;
import fooddelivery.validation.RestaurantAvailableHandler;

/** Client code: builds and wires the objects, then runs the demo scenarios. */
public class Main {

    public static void main(String[] args) {

        section("Setup");

        // Domain objects (Decorator from Lab 2)
        Customer alex = new Customer("alex@gmail.com", "Alex", "Chisinau");
        Food pizza = new FoodConcrete("Pizza", new BigDecimal("12.50"));
        Food burger = new FoodConcrete("Cheeseburger", new BigDecimal("7.50"));
        Food steak = new FoodConcrete("Steak", new BigDecimal("13.50"));
        Food steakDeluxe = new BaconDecorator(new CheeseDecorator(steak));

        Menu menu = new Menu();
        menu.addItem(pizza);
        menu.addItem(burger);
        menu.addItem(steak);
        Restaurant restaurant = new Restaurant("McDonalds", "Ciocani", menu);

        // Observer: one subject, four observers (two created by the Lab 1 factories)
        OrderSubject events = new OrderEventPublisher();
        OrderObserver email = new EmailFactory().create();
        OrderObserver sms = new SMSFactory().create();
        OrderObserver kitchen = new KitchenDisplay();
        OrderObserver courier = new CourierDispatcher();
        events.subscribe(email);
        events.subscribe(sms);
        events.subscribe(kitchen);
        events.subscribe(courier);

        // Chain of Responsibility: each handler checks one rule
        OrderHandler validationChain = new NotEmptyHandler();
        validationChain.setNext(new OrderStatusHandler())
                .setNext(new ItemQuantityHandler())
                .setNext(new RestaurantAvailableHandler())
                .setNext(new MinimumAmountHandler(new BigDecimal("10.00")));

        // Facade (Lab 2) that ties everything together
        CheckoutFacade checkout = new CheckoutFacade(
                choosePayment(), validationChain, new OrderService(new OrderPrinting()));

        section("1. Successful checkout: Chain -> Payment -> State -> Observers");
        Order order = new Order.Builder()
                .customer(alex)
                .restaurant(restaurant)
                .items(List.of(new OrderItem(steakDeluxe, 2), new OrderItem(pizza, 1)))
                .events(events)
                .build();
        checkout.checkout(order);

        section("2. Delivery: the SMS observer unsubscribes at runtime");
        events.unsubscribe(sms);
        order.advance(); // PREPARING -> DELIVERING
        order.advance(); // DELIVERING -> DELIVERED

        section("3. The State refuses illegal actions");
        attempt("cancel a delivered order", order::cancel);
        attempt("advance a delivered order", order::advance);

        section("4. The Chain rejects invalid orders before any payment");
        Order tooSmall = new Order.Builder()
                .customer(alex).restaurant(restaurant)
                .items(List.of(new OrderItem(burger, 1)))
                .events(events)
                .build();
        checkout.checkout(tooSmall);
        System.out.println("Order #" + tooSmall.getId() + " is still " + tooSmall.getStatus());

        Order zeroQuantity = new Order.Builder()
                .customer(alex).restaurant(restaurant)
                .items(List.of(new OrderItem(pizza, 2), new OrderItem(burger, 0)))
                .events(events)
                .build();
        checkout.checkout(zeroQuantity);

        section("5. Customer cancels, then the cancelled order cannot be checked out");
        Order changedMind = new Order.Builder()
                .customer(alex).restaurant(restaurant)
                .items(List.of(new OrderItem(pizza, 2)))
                .events(events)
                .build();
        changedMind.cancel(); // CREATED -> CANCELLED, observers are told
        checkout.checkout(changedMind);
    }

    /** Uses the real Stripe adapter when a key is configured, otherwise a local card payment. */
    private static PaymentService choosePayment() {
        String key = System.getenv("STRIPE_SECRET_KEY");
        if (key != null && !key.isBlank()) {
            System.out.println("[PAYMENT] Using Stripe (test mode) through PaymentAdapter");
            return new PaymentAdapter(new StripePaymentGateway());
        }
        System.out.println("[PAYMENT] STRIPE_SECRET_KEY not set, using local CardPayment");
        return new CardPayment();
    }

    private static void attempt(String description, Runnable action) {
        try {
            action.run();
        } catch (IllegalStateException e) {
            System.out.println("[STATE] Refused to " + description + ": " + e.getMessage());
        }
    }

    private static void section(String title) {
        System.out.println();
        System.out.println("==================== " + title + " ====================");
    }
}
