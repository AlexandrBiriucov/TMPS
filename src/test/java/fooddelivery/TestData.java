package fooddelivery;

import java.math.BigDecimal;
import java.util.List;

import fooddelivery.model.Customer;
import fooddelivery.model.Food;
import fooddelivery.model.FoodConcrete;
import fooddelivery.model.Menu;
import fooddelivery.model.Order;
import fooddelivery.model.OrderItem;
import fooddelivery.model.Restaurant;
import fooddelivery.observer.OrderSubject;
import fooddelivery.validation.ItemQuantityHandler;
import fooddelivery.validation.MinimumAmountHandler;
import fooddelivery.validation.NotEmptyHandler;
import fooddelivery.validation.OrderHandler;
import fooddelivery.validation.OrderStatusHandler;
import fooddelivery.validation.RestaurantAvailableHandler;

/** Small helpers so every test can build objects in one line. */
final class TestData {
    private TestData() { }

    static Food steak() {
        return new FoodConcrete("Steak", new BigDecimal("13.50"));
    }

    static Order orderOf(Food food, int quantity) {
        return builder(List.of(new OrderItem(food, quantity))).build();
    }

    static Order orderOf(Food food, int quantity, OrderSubject events) {
        return builder(List.of(new OrderItem(food, quantity))).events(events).build();
    }

    static Order.Builder builder(List<OrderItem> items) {
        return new Order.Builder()
                .customer(new Customer("alex@gmail.com", "Alex", "Chisinau"))
                .restaurant(new Restaurant("McDonalds", "Ciocani", new Menu()))
                .items(items);
    }

    /** The same chain Main uses. */
    static OrderHandler standardChain() {
        OrderHandler chain = new NotEmptyHandler();
        chain.setNext(new OrderStatusHandler())
                .setNext(new ItemQuantityHandler())
                .setNext(new RestaurantAvailableHandler())
                .setNext(new MinimumAmountHandler(new BigDecimal("10.00")));
        return chain;
    }
}
