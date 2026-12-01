package fooddelivery.model;

import java.math.BigDecimal;
import java.util.List;

import fooddelivery.observer.OrderEventPublisher;
import fooddelivery.observer.OrderStatusEvent;
import fooddelivery.observer.OrderSubject;
import fooddelivery.state.OrderLifecycle;
import fooddelivery.state.OrderState;
import fooddelivery.util.OrderIdGenerator;

/**
 * Domain model and State-pattern context.
 * The order delegates pay/advance/cancel to its current {@link OrderState} and
 * announces every change to the {@link OrderSubject} (Observer pattern).
 */
public class Order {
    private final int orderId;
    private final Customer customer;
    private final Restaurant restaurant;
    private final List<OrderItem> items;
    private final OrderLifecycle lifecycle;
    private final OrderSubject events;
    private OrderState state;

    Order(Builder builder) {
        this.orderId = OrderIdGenerator.getInstance().nextId();
        this.customer = builder.customer;
        this.restaurant = builder.restaurant;
        this.items = builder.items;
        this.lifecycle = builder.lifecycle != null ? builder.lifecycle : OrderLifecycle.standard();
        this.events = builder.events != null ? builder.events : new OrderEventPublisher();
        this.state = lifecycle.initial();
    }

    // ---- State pattern: actions are delegated to the current state ----

    public void pay() {
        transitionTo(state.pay(this));
    }

    public void advance() {
        transitionTo(state.advance(this));
    }

    public void cancel() {
        transitionTo(state.cancel(this));
    }

    private void transitionTo(OrderState next) {
        OrderState previous = state;
        state = next;
        System.out.println("[STATE] Order #" + orderId + ": " + previous.getName() + " -> " + next.getName());
        events.notifyObservers(new OrderStatusEvent(this, previous.getName(), next.getName()));
    }

    public String getStatus() {
        return state.getName();
    }

    public boolean isFinished() {
        return state.isFinal();
    }

    public OrderLifecycle getLifecycle() {
        return lifecycle;
    }

    // ---- plain data ----

    public int getId() {
        return orderId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Restaurant getRestaurant() {
        return restaurant;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public BigDecimal getTotal() {
        return items.stream().map(OrderItem::getSubTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public static class Builder {

        private Customer customer;
        private Restaurant restaurant;
        private List<OrderItem> items;
        private OrderLifecycle lifecycle;
        private OrderSubject events;

        public Builder customer(Customer customer) {
            this.customer = customer;
            return this;
        }

        public Builder restaurant(Restaurant restaurant) {
            this.restaurant = restaurant;
            return this;
        }

        public Builder items(List<OrderItem> items) {
            this.items = List.copyOf(items);
            return this;
        }

        /** Optional: which states the order goes through (default: standard lifecycle). */
        public Builder lifecycle(OrderLifecycle lifecycle) {
            this.lifecycle = lifecycle;
            return this;
        }

        /** Optional: where state changes are announced (default: a publisher with no subscribers). */
        public Builder events(OrderSubject events) {
            this.events = events;
            return this;
        }

        public Order build() {
            return new Order(this);
        }
    }
}
